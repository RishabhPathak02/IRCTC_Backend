package com.irctc.backend.repository;

import com.irctc.backend.entity.TrainRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainRouteRepository extends JpaRepository<TrainRoute, Long> {

    @Query("SELECT r1.trainId FROM TrainRoute r1 JOIN TrainRoute r2 ON r1.trainId = r2.trainId " +
            "WHERE r1.stationCode = :source " +
            "AND r2.stationCode = :destination " +
            "AND r1.stopSequence < r2.stopSequence")
    List<Long> findValidTrainIdsForRoute(
            @Param("source") String source,
            @Param("destination") String destination
    );
    // Fetch all routes for the valid trains, filtered to just the source and destination stations
    List<TrainRoute> findByTrainIdInAndStationCodeIn(List<Long> trainIds, List<String> stationCodes);
}