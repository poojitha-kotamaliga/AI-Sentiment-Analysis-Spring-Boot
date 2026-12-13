package com.example.sentiment.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sentiment_analysis")
public class Sentiment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 5000)
    private String text;

    @Column(nullable = false, length = 20)
    private String sentiment;

    @Column(length = 2000)
    private String explanation;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Sentiment() {
    }

    public Sentiment(String text, String sentiment, String explanation) {
        this.text = text;
        this.sentiment = sentiment;
        this.explanation = explanation;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    public void beforeSave() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public String getText() { return text; }
    public String getSentiment() { return sentiment; }
    public String getExplanation() { return explanation; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setText(String text) { this.text = text; }
    public void setSentiment(String sentiment) { this.sentiment = sentiment; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
