package com.queryvectordb.client;

import com.queryvectordb.config.OllamaProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class LanguageModelClient {

    private final OllamaClient ollamaClient;
    private final OllamaProperties properties;

    public LanguageModelClient(
            OllamaClient ollamaClient,
            OllamaProperties properties) {

        this.ollamaClient = ollamaClient;
        this.properties = properties;
    }

    public String generate(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("Prompt cannot be empty");
        }

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", properties.getLanguageModel());
        requestBody.put("prompt", prompt);
        requestBody.put("stream", false);

        Map<String, Object> response = ollamaClient.post(
                "/api/generate",
                requestBody
        );

        Object generatedText = response.get("response");

        if (generatedText == null) {
            throw new IllegalStateException(
                    "Ollama did not return generated text"
            );
        }

        return generatedText.toString().trim();
    }
}
