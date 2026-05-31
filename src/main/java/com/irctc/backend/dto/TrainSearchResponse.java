package com.irctc.backend.dto;

import java.time.LocalTime;

public record TrainSearchResponse(
        Long trainId,
        String trainNumber,
        String trainName,
        LocalTime departureTime, // Time it leaves the user's requested source
        LocalTime arrivalTime,   // Time it reaches the user's requested destination
        Integer distance         // Distance covered between the two stations
) {}