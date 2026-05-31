package com.irctc.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookingRequest(
        @NotNull Long trainId,
        @NotBlank String sourceStation,
        @NotBlank String destinationStation,
        @Min(1) int passengerCount
) {}