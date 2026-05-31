package com.irctc.backend.controller;

import com.irctc.backend.dto.BookingRequest;
import com.irctc.backend.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<String> bookTicket(@Valid @RequestBody BookingRequest request, Principal principal) {
        // 'principal.getName()' safely extracts the email we set in the JwtAuthenticationFilter
        String pnr = bookingService.bookTicket(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body("Booking Successful! PNR: " + pnr);
    }
}