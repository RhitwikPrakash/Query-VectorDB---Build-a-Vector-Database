package com.queryvectordb.controller;

import com.queryvectordb.dto.HnswInfoResponse;
import com.queryvectordb.dto.VectorStatsResponse;
import com.queryvectordb.index.VectorIndexManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/index")
public class IndexController {

    private final VectorIndexManager vectorIndexManager;

    public IndexController(VectorIndexManager vectorIndexManager) {
        this.vectorIndexManager = vectorIndexManager;
    }

    @GetMapping("/stats")
    public VectorStatsResponse getStats() {
        return vectorIndexManager.getStats();
    }

    @GetMapping("/hnsw")
    public HnswInfoResponse getHnswInfo() {
        return vectorIndexManager.getHnswInfo();
    }
}
