package com.irctc.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalTime;

@Entity
@Table(
        name = "train_routes",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"train_id", "stop_sequence"})},
        indexes = {
                @Index(name = "idx_route_station", columnList = "station_code"),
                @Index(name = "idx_route_train", columnList = "train_id")
        }
)
@Getter
@Setter
public class TrainRoute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "train_id", nullable = false)
    private Long trainId;

    @Column(name = "station_code", nullable = false, length = 10)
    private String stationCode;

    @Column(name = "stop_sequence", nullable = false)
    private Integer stopSequence;

    @Column(name = "arrival_time", nullable = false)
    private LocalTime arrivalTime;

    @Column(name = "departure_time", nullable = false)
    private LocalTime departureTime;

    @Column(name = "distance_from_source", nullable = false)
    private Integer distanceFromSource;
}