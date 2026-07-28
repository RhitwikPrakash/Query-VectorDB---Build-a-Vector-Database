package com.queryvectordb.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class EmbeddingClient {

    private final RestClient restClient;
    private final String apiKey;
    private final String embeddingModel;

    public EmbeddingClient(
            @Value("${gemini.base-url}") String baseUrl,
            @Value("${gemini.api-key}") String apiKey,
            @Value("${gemini.embedding-model}") String embeddingModel) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        this.apiKey = apiKey;
        this.embeddingModel = embeddingModel;
    }

    public double[] createEmbedding(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Embedding text cannot be empty");
        }

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY is not configured");
        }

        Map<String, Object> requestBody = Map.of(
                "model", "models/" + embeddingModel,
                "content", Map.of(
                        "parts", List.of(
                                Map.of("text", text)
                        )
                )
        );

        Map<String, Object> response = restClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1beta/models/{model}:embedContent")
                        .queryParam("key", apiKey)
                        .build(embeddingModel))
                .body(requestBody)
                .retrieve()
                .body(Map.class);

        if (response == null) {
            throw new IllegalStateException("Gemini returned an empty embedding response");
        }

        Object embeddingValue = response.get("embedding");

        if (!(embeddingValue instanceof Map<?, ?> embeddingMap)) {
            throw new IllegalStateException("Gemini did not return a valid embedding object");
        }

        Object valuesValue = embeddingMap.get("values");

        if (!(valuesValue instanceof List<?> values) || values.isEmpty()) {
            throw new IllegalStateException("Gemini did not return embedding values");
        }

        double[] embedding = new double[values.size()];

        for (int i = 0; i < values.size(); i++) {
            Object value = values.get(i);

            if (!(value instanceof Number number)) {
                throw new IllegalStateException("Embedding contains a non-numeric value");
            }

            embedding[i] = number.doubleValue();
        }

        return embedding;
    }
}
