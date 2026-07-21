package com.queryvectordb.controller;

import com.queryvectordb.dto.DocumentRequest;
import com.queryvectordb.model.DocumentChunk;
import com.queryvectordb.service.DocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public List<DocumentChunk> insertDocument(
            @RequestBody DocumentRequest request) {

        return documentService.insertDocument(request);
    }

    @GetMapping
    public List<DocumentChunk> getAllChunks() {
        return documentService.getAllChunks();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentChunk> getChunk(@PathVariable int id) {
        DocumentChunk chunk = documentService.getChunk(id);

        if (chunk == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(chunk);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChunk(@PathVariable int id) {
        boolean deleted = documentService.deleteChunk(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
