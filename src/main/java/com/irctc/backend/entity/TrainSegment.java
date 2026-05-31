package com.irctc.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "train_segments",
        indexes = {
                @Index(name = "idx_segment_train", columnList = "train_id")
        }
)
@Getter
@Setter
public class TrainSegment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "train_id", nullable = false)
    private Long trainId;

    @Column(name = "source_station", nullable = false, length = 10)
    private String sourceStation;

    @Column(name = "destination_station", nullable = false, length = 10)
    private String destinationStation;

    @Column(name = "segment_sequence", nullable = false)
    private Integer segmentSequence;

    @Column(name = "available_seats", nullable = false)
    private Integer availableSeats;

    @Version
    private Long version; // Crucial for 100x scale concurrency control
}