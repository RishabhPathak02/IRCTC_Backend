package com.irctc.backend.controller;

import com.irctc.backend.dto.TrainSearchResponse;
import com.irctc.backend.service.TrainSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/trains")
@RequiredArgsConstructor
public class TrainController {

    private final TrainSearchService trainSearchService;

    @GetMapping("/search")
    public ResponseEntity<List<TrainSearchResponse>> searchTrains(
            @RequestParam String source,
            @RequestParam String destination) {

        List<TrainSearchResponse> responses = trainSearchService.searchTrains(source, destination);
        return ResponseEntity.ok(responses);
    }
}