package com.example.sentiment.dto;

public record SentimentSummary(
        long total,
        long positive,
        long negative,
        long neutral
) {
}
