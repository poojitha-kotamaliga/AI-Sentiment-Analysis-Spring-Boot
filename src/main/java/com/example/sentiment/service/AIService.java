package com.example.sentiment.service;

import com.example.sentiment.dto.AIResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;
import java.util.Set;

@Service
public class AIService {

    private static final Set<String> ALLOWED = Set.of("POSITIVE", "NEGATIVE", "NEUTRAL");

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;

    public AIService(
            RestClient.Builder builder,
            ObjectMapper objectMapper,
            @Value("${ollama.base-url}") String baseUrl,
            @Value("${ollama.model}") String model) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.objectMapper = objectMapper;
        this.model = model;
    }

    public AIResult analyze(String text) {
        String prompt = """
                Classify the sentiment of the text below.
                Choose exactly one label: POSITIVE, NEGATIVE, or NEUTRAL.
                Consider the meaning and context, not just individual words.
                Return ONLY valid JSON in this exact format:
                {"sentiment":"POSITIVE","explanation":"Short reason"}
                Do not add markdown or text outside the JSON.

                Text: %s
                """.formatted(text);

        Map<String, Object> request = Map.of(
                "model", model,
                "stream", false,
                "format", "json",
                "messages", new Object[]{
                        Map.of("role", "user", "content", prompt)
                }
        );

        try {
            JsonNode response = restClient.post()
                    .uri("/api/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null || response.path("message").path("content").isMissingNode()) {
                throw new IllegalStateException("Ollama returned an empty response");
            }

            String content = response.path("message").path("content").asText();
            JsonNode result = objectMapper.readTree(stripMarkdown(content));

            String sentiment = result.path("sentiment").asText("").trim().toUpperCase();
            String explanation = result.path("explanation").asText("Sentiment classified by AI.");

            if (!ALLOWED.contains(sentiment)) {
                throw new IllegalStateException("AI returned an invalid sentiment label: " + sentiment);
            }

            return new AIResult(sentiment, explanation);

        } catch (RestClientException ex) {
            throw new IllegalStateException(
                    "Could not connect to Ollama. Check that Ollama is running and the model is installed.", ex);
        } catch (Exception ex) {
            if (ex instanceof IllegalStateException) {
                throw (IllegalStateException) ex;
            }
            throw new IllegalStateException("Could not understand the AI model response.", ex);
        }
    }

    private String stripMarkdown(String content) {
        String cleaned = content.trim();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceFirst("^```(?:json)?\\s*", "");
            cleaned = cleaned.replaceFirst("\\s*```$", "");
        }
        return cleaned.trim();
    }
}
