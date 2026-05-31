package com.irctc.backend.service;

import com.irctc.backend.dto.TrainSearchResponse;
import com.irctc.backend.entity.Train;
import com.irctc.backend.entity.TrainRoute;
import com.irctc.backend.repository.TrainRepository;
import com.irctc.backend.repository.TrainRouteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrainSearchService {

    private final TrainRouteRepository trainRouteRepository;
    private final TrainRepository trainRepository;

    public List<TrainSearchResponse> searchTrains(String sourceStation, String destinationStation) {
        log.info("Searching trains from {} to {}", sourceStation, destinationStation);

        // 1. Get valid train IDs
        List<Long> validTrainIds = trainRouteRepository.findValidTrainIdsForRoute(sourceStation, destinationStation);

        if (validTrainIds.isEmpty()) {
            return List.of();
        }

        // 2. Fetch Train details (1 Query)
        List<Train> trains = trainRepository.findByIdIn(validTrainIds);

        // 3. Fetch Route details for arrival/departure times (1 Query)
        List<TrainRoute> routes = trainRouteRepository.findByTrainIdInAndStationCodeIn(
                validTrainIds,
                List.of(sourceStation, destinationStation)
        );

        // 4. Group routes by trainId for fast O(1) in-memory lookup
        Map<Long, List<TrainRoute>> routeMap = routes.stream()
                .collect(Collectors.groupingBy(TrainRoute::getTrainId));

        // 5. Map everything to the DTO
        return trains.stream().map(train -> {
            List<TrainRoute> trainRoutes = routeMap.get(train.getId());

            TrainRoute sourceRoute = trainRoutes.stream()
                    .filter(r -> r.getStationCode().equals(sourceStation))
                    .findFirst().orElseThrow();

            TrainRoute destRoute = trainRoutes.stream()
                    .filter(r -> r.getStationCode().equals(destinationStation))
                    .findFirst().orElseThrow();

            int distanceCovered = destRoute.getDistanceFromSource() - sourceRoute.getDistanceFromSource();

            return new TrainSearchResponse(
                    train.getId(),
                    train.getTrainNumber(),
                    train.getTrainName(),
                    sourceRoute.getDepartureTime(),
                    destRoute.getArrivalTime(),
                    distanceCovered
            );
        }).collect(Collectors.toList());
    }
}