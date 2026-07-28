package com.queryvectordb.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class LanguageModelClient {

    private final RestClient restClient;
    private final String apiKey;
    private final String languageModel;

    public LanguageModelClient(
            @Value("${gemini.base-url}") String baseUrl,
            @Value("${gemini.api-key}") String apiKey,
            @Value("${gemini.language-model}") String languageModel) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        this.apiKey = apiKey;
        this.languageModel = languageModel;
    }

    public String generate(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("Prompt cannot be empty");
        }

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY is not configured");
        }

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                )
        );

        Map<String, Object> response = restClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1beta/models/{model}:generateContent")
                        .queryParam("key", apiKey)
                        .build(languageModel))
                .body(requestBody)
                .retrieve()
                .body(Map.class);

        if (response == null) {
            throw new IllegalStateException("Gemini returned an empty response");
        }

        Object candidatesValue = response.get("candidates");

        if (!(candidatesValue instanceof List<?> candidates) || candidates.isEmpty()) {
            throw new IllegalStateException("Gemini did not return generated text");
        }

        Object firstCandidate = candidates.get(0);

        if (!(firstCandidate instanceof Map<?, ?> candidateMap)) {
            throw new IllegalStateException("Gemini response candidate is invalid");
        }

        Object contentValue = candidateMap.get("content");

        if (!(contentValue instanceof Map<?, ?> contentMap)) {
            throw new IllegalStateException("Gemini response content is invalid");
        }

        Object partsValue = contentMap.get("parts");

        if (!(partsValue instanceof List<?> parts) || parts.isEmpty()) {
            throw new IllegalStateException("Gemini response parts are empty");
        }

        Object firstPart = parts.get(0);

        if (!(firstPart instanceof Map<?, ?> partMap)) {
            throw new IllegalStateException("Gemini response part is invalid");
        }

        Object textValue = partMap.get("text");

        if (textValue == null) {
            throw new IllegalStateException("Gemini did not return text");
        }

        return textValue.toString().trim();
    }
}
