package com.queryvectordb.service;

import com.queryvectordb.dto.BatchInsertRequest;
import com.queryvectordb.dto.BatchInsertResponse;
import com.queryvectordb.dto.InsertVectorRequest;
import com.queryvectordb.model.VectorItem;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class VectorBatchService {

    private final VectorService vectorService;

    public VectorBatchService(VectorService vectorService) {
        this.vectorService = vectorService;
    }

    public BatchInsertResponse insertBatch(BatchInsertRequest request) {
        validateRequest(request);

        List<VectorItem> insertedVectors = new ArrayList<>();

        for (InsertVectorRequest vector : request.getVectors()) {
            insertedVectors.add(vectorService.insertVector(vector));
        }

        return new BatchInsertResponse(insertedVectors);
    }

    private void validateRequest(BatchInsertRequest request) {
        if (request == null
                || request.getVectors() == null
                || request.getVectors().isEmpty()) {

            throw new IllegalArgumentException(
                    "Batch must contain at least one vector"
            );
        }

        Set<Integer> batchIds = new HashSet<>();

        for (InsertVectorRequest vector : request.getVectors()) {
            validateVector(vector);

            if (!batchIds.add(vector.getId())) {
                throw new IllegalArgumentException(
                        "Batch contains duplicate vector ID: "
                                + vector.getId()
                );
            }

            if (vectorService.getVector(vector.getId()) != null) {
                throw new IllegalArgumentException(
                        "A vector with ID " + vector.getId()
                                + " already exists"
                );
            }
        }
    }

    private void validateVector(InsertVectorRequest vector) {
        if (vector == null) {
            throw new IllegalArgumentException(
                    "Batch cannot contain a null vector"
            );
        }

        if (vector.getId() < 0) {
            throw new IllegalArgumentException(
                    "Vector ID cannot be negative"
            );
        }

        if (vector.getText() == null || vector.getText().isBlank()) {
            throw new IllegalArgumentException(
                    "Vector text cannot be empty"
            );
        }

        if (vector.getEmbedding() == null
                || vector.getEmbedding().length == 0) {

            throw new IllegalArgumentException(
                    "Vector embedding cannot be null or empty"
            );
        }
    }
}
