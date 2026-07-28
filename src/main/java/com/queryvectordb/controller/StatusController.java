package com.queryvectordb.controller;

import com.queryvectordb.repository.DocumentRepository;
import com.queryvectordb.repository.VectorRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/status")
public class StatusController {

    private final String apiKey;
    private final String embeddingModel;
    private final String languageModel;
    private final VectorRepository vectorRepository;
    private final DocumentRepository documentRepository;

    public StatusController(
            @Value("${gemini.api-key}") String apiKey,
            @Value("${gemini.embedding-model}") String embeddingModel,
            @Value("${gemini.language-model}") String languageModel,
            VectorRepository vectorRepository,
            DocumentRepository documentRepository) {

        this.apiKey = apiKey;
        this.embeddingModel = embeddingModel;
        this.languageModel = languageModel;
        this.vectorRepository = vectorRepository;
        this.documentRepository = documentRepository;
    }

    @GetMapping
    public Map<String, Object> getStatus() {
        Map<String, Object> status = new LinkedHashMap<>();

        boolean geminiConfigured = apiKey != null && !apiKey.isBlank();

        status.put("application", "running");

        // Kept as ollamaAvailable so existing frontend code does not break.
        status.put("ollamaAvailable", geminiConfigured);

        status.put("aiProvider", "Gemini API");
        status.put("embeddingModel", embeddingModel);
        status.put("languageModel", languageModel);
        status.put("vectorCount", vectorRepository.size());
        status.put("documentChunkCount", documentRepository.size());

        return status;
    }
}
