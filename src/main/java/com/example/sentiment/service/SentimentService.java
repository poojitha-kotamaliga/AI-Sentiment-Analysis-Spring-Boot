package com.example.sentiment.service;

import com.example.sentiment.dto.AIResult;
import com.example.sentiment.dto.SentimentResponse;
import com.example.sentiment.dto.SentimentSummary;
import com.example.sentiment.model.Sentiment;
import com.example.sentiment.repository.SentimentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SentimentService {

    private final SentimentRepository repository;
    private final AIService aiService;

    public SentimentService(SentimentRepository repository, AIService aiService) {
        this.repository = repository;
        this.aiService = aiService;
    }

    public SentimentResponse analyze(String text) {
        AIResult aiResult = aiService.analyze(text);
        Sentiment saved = repository.save(
                new Sentiment(text, aiResult.sentiment(), aiResult.explanation()));
        return toResponse(saved);
    }

    public List<SentimentResponse> getHistory() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public SentimentResponse getById(Long id) {
        Sentiment item = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sentiment record not found"));
        return toResponse(item);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sentiment record not found");
        }
        repository.deleteById(id);
    }

    public SentimentSummary getSummary() {
        long positive = repository.countBySentiment("POSITIVE");
        long negative = repository.countBySentiment("NEGATIVE");
        long neutral = repository.countBySentiment("NEUTRAL");
        return new SentimentSummary(positive + negative + neutral, positive, negative, neutral);
    }

    private SentimentResponse toResponse(Sentiment item) {
        return new SentimentResponse(
                item.getId(),
                item.getText(),
                item.getSentiment(),
                item.getExplanation(),
                item.getCreatedAt());
    }
}
