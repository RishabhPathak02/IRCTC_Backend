package com.irctc.backend.repository;

import com.irctc.backend.entity.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainRepository extends JpaRepository<Train, Long> {

    // 🔥 THIS is the 12 LPA optimization. One single query using the IN clause!
    List<Train> findByIdIn(List<Long> ids);
}