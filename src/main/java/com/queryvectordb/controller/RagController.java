package com.queryvectordb.controller;

import com.queryvectordb.dto.QuestionRequest;
import com.queryvectordb.dto.RagResponse;
import com.queryvectordb.service.RagService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/ask")
    public RagResponse ask(@RequestBody QuestionRequest request) {
        return ragService.ask(request);
    }
}
