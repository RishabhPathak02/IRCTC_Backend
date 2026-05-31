package com.irctc.backend.service;

import com.irctc.backend.dto.BookingRequest;
import com.irctc.backend.entity.TrainRoute;
import com.irctc.backend.entity.TrainSegment;
import com.irctc.backend.repository.TrainRouteRepository;
import com.irctc.backend.repository.TrainSegmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final TrainRouteRepository trainRouteRepository;
    private final TrainSegmentRepository trainSegmentRepository;

    @Transactional // CRITICAL: Makes the entire multi-segment booking atomic
    public String bookTicket(BookingRequest request, String userEmail) {
        log.info("User {} booking {} seats on train {} from {} to {}",
                userEmail, request.passengerCount(), request.trainId(), request.sourceStation(), request.destinationStation());

        // 1. Find the sequence numbers for the source and destination
        List<TrainRoute> routes = trainRouteRepository.findByTrainIdInAndStationCodeIn(
                List.of(request.trainId()),
                List.of(request.sourceStation(), request.destinationStation())
        );

        int startSeq = routes.stream().filter(r -> r.getStationCode().equals(request.sourceStation())).findFirst().orElseThrow().getStopSequence();
        int endSeq = routes.stream().filter(r -> r.getStationCode().equals(request.destinationStation())).findFirst().orElseThrow().getStopSequence();

        // 2. Fetch all segments the passenger will travel through
        // Note: We use (endSeq - 1) because the passenger gets off at the destination, freeing the seat for the final segment
        List<TrainSegment> segments = trainSegmentRepository.findByTrainIdAndSegmentSequenceBetween(
                request.trainId(), startSeq, endSeq - 1
        );

        // 3. Verify seat availability across ALL segments
        for (TrainSegment segment : segments) {
            if (segment.getAvailableSeats() < request.passengerCount()) {
                throw new RuntimeException("Booking failed: Seats not available on segment " + segment.getSourceStation() + " to " + segment.getDestinationStation());
            }
        }

        // 4. Deduct inventory (This is where @Version protects us!)
        for (TrainSegment segment : segments) {
            segment.setAvailableSeats(segment.getAvailableSeats() - request.passengerCount());
        }
        trainSegmentRepository.saveAll(segments);

        // 5. Generate PNR
        String pnr = UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        log.info("Successfully generated PNR: {}", pnr);

        // In a real system, we would also save this to a `bookings` table mapped to the user here.
        return pnr;
    }
}