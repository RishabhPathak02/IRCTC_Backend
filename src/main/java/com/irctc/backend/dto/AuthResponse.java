package com.irctc.backend.dto;

public record AuthResponse(
        String token,
        String email,
        String role
) {}