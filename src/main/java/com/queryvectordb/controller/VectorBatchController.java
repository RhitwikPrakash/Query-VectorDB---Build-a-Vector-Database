package com.queryvectordb.controller;

import com.queryvectordb.dto.BatchInsertRequest;
import com.queryvectordb.dto.BatchInsertResponse;
import com.queryvectordb.service.VectorBatchService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vectors/batch")
public class VectorBatchController {

    private final VectorBatchService vectorBatchService;

    public VectorBatchController(VectorBatchService vectorBatchService) {
        this.vectorBatchService = vectorBatchService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BatchInsertResponse insertBatch(
            @RequestBody BatchInsertRequest request) {

        return vectorBatchService.insertBatch(request);
    }
}
