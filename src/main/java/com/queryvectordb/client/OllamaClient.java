package com.queryvectordb.client;

import com.queryvectordb.config.OllamaProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class OllamaClient {

    private final RestClient restClient;

    public OllamaClient(OllamaProperties properties) {
        this.restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .build();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> post(
            String path,
            Map<String, Object> requestBody) {

        Map<String, Object> response = restClient.post()
                .uri(path)
                .body(requestBody)
                .retrieve()
                .body(Map.class);

        if (response == null) {
            throw new IllegalStateException("Ollama returned an empty response");
        }

        return response;
    }

    public boolean isAvailable() {
        try {
            restClient.get()
                    .uri("/api/tags")
                    .retrieve()
                    .toBodilessEntity();

            return true;
        } catch (Exception exception) {
            return false;
        }
    }
}
