package com.queryvectordb.client;

import com.queryvectordb.config.OllamaProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class EmbeddingClient {

    private final OllamaClient ollamaClient;
    private final OllamaProperties properties;

    public EmbeddingClient(
            OllamaClient ollamaClient,
            OllamaProperties properties) {

        this.ollamaClient = ollamaClient;
        this.properties = properties;
    }

    public double[] createEmbedding(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Embedding text cannot be empty");
        }

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", properties.getEmbeddingModel());
        requestBody.put("input", text);

        Map<String, Object> response = ollamaClient.post(
                "/api/embed",
                requestBody
        );

        Object embeddingsValue = response.get("embeddings");

        if (!(embeddingsValue instanceof List<?> embeddings)
                || embeddings.isEmpty()
                || !(embeddings.get(0) instanceof List<?> values)) {

            throw new IllegalStateException(
                    "Ollama did not return a valid embedding"
            );
        }

        double[] embedding = new double[values.size()];

        for (int i = 0; i < values.size(); i++) {
            Object value = values.get(i);

            if (!(value instanceof Number number)) {
                throw new IllegalStateException(
                        "Embedding contains a non-numeric value"
                );
            }

            embedding[i] = number.doubleValue();
        }

        return embedding;
    }
}
