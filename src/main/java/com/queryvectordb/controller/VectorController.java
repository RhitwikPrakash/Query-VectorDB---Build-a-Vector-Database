package com.queryvectordb.controller;

import com.queryvectordb.dto.InsertVectorRequest;
import com.queryvectordb.dto.SearchRequest;
import com.queryvectordb.dto.SearchResponse;
import com.queryvectordb.model.VectorItem;
import com.queryvectordb.service.VectorService;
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
@RequestMapping("/api/vectors")
public class VectorController {

    private final VectorService vectorService;

    public VectorController(VectorService vectorService) {
        this.vectorService = vectorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VectorItem insertVector(
            @RequestBody InsertVectorRequest request) {

        return vectorService.insertVector(request);
    }

    @GetMapping
    public List<VectorItem> getAllVectors() {
        return vectorService.getAllVectors();
    }

    @GetMapping("/{id}")
    public ResponseEntity<VectorItem> getVector(@PathVariable int id) {
        VectorItem item = vectorService.getVector(id);

        if (item == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(item);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVector(@PathVariable int id) {
        boolean deleted = vectorService.deleteVector(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/search")
    public SearchResponse search(@RequestBody SearchRequest request) {
        return vectorService.search(request);
    }
}
