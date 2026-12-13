package com.example.sentiment.controller;

import com.example.sentiment.dto.SentimentRequest;
import com.example.sentiment.dto.SentimentResponse;
import com.example.sentiment.dto.SentimentSummary;
import com.example.sentiment.service.SentimentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sentiment")
public class SentimentController {

    private final SentimentService service;

    public SentimentController(SentimentService service) {
        this.service = service;
    }

    @PostMapping("/analyze")
    public ResponseEntity<SentimentResponse> analyze(
            @Valid @RequestBody SentimentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.analyze(request.getText().trim()));
    }

    @GetMapping("/history")
    public List<SentimentResponse> history() {
        return service.getHistory();
    }

    @GetMapping("/{id}")
    public SentimentResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(Map.of("message", "Sentiment record deleted successfully"));
    }

    @GetMapping("/summary")
    public SentimentSummary summary() {
        return service.getSummary();
    }
}
