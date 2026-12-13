package com.example.sentiment.repository;

import com.example.sentiment.model.Sentiment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SentimentRepository extends JpaRepository<Sentiment, Long> {
    long countBySentiment(String sentiment);
}
