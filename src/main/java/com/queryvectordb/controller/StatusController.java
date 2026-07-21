package com.queryvectordb.controller;

import com.queryvectordb.client.OllamaClient;
import com.queryvectordb.config.OllamaProperties;
import com.queryvectordb.repository.DocumentRepository;
import com.queryvectordb.repository.VectorRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/status")
public class StatusController {

    private final OllamaClient ollamaClient;
    private final OllamaProperties ollamaProperties;
    private final VectorRepository vectorRepository;
    private final DocumentRepository documentRepository;

    public StatusController(
            OllamaClient ollamaClient,
            OllamaProperties ollamaProperties,
            VectorRepository vectorRepository,
            DocumentRepository documentRepository) {

        this.ollamaClient = ollamaClient;
        this.ollamaProperties = ollamaProperties;
        this.vectorRepository = vectorRepository;
        this.documentRepository = documentRepository;
    }

    @GetMapping
    public Map<String, Object> getStatus() {
        Map<String, Object> status = new LinkedHashMap<>();

        status.put("application", "running");
        status.put("ollamaAvailable", ollamaClient.isAvailable());
        status.put(
                "embeddingModel",
                ollamaProperties.getEmbeddingModel()
        );
        status.put(
                "languageModel",
                ollamaProperties.getLanguageModel()
        );
        status.put("vectorCount", vectorRepository.size());
        status.put("documentChunkCount", documentRepository.size());

        return status;
    }
}
