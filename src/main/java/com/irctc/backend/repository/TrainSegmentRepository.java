package com.irctc.backend.repository;

import com.irctc.backend.entity.TrainSegment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainSegmentRepository extends JpaRepository<TrainSegment, Long> {

    // Fetches all segments a passenger will occupy during their journey
    List<TrainSegment> findByTrainIdAndSegmentSequenceBetween(
            Long trainId,
            Integer startSequence,
            Integer endSequence
    );
}