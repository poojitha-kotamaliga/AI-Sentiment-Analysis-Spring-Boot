package com.example.sentiment.dto;

import java.time.LocalDateTime;

public record SentimentResponse(
        Long id,
        String text,
        String sentiment,
        String explanation,
        LocalDateTime createdAt
) {
}
