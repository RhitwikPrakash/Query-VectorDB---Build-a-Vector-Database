package com.queryvectordb.service;

import com.queryvectordb.dto.BatchInsertRequest;
import com.queryvectordb.dto.InsertVectorRequest;
import com.queryvectordb.dto.SnapshotImportResponse;
import com.queryvectordb.dto.VectorSnapshot;
import com.queryvectordb.model.VectorItem;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class VectorSnapshotService {

    private final VectorService vectorService;
    private final VectorBatchService vectorBatchService;

    public VectorSnapshotService(
            VectorService vectorService,
            VectorBatchService vectorBatchService) {

        this.vectorService = vectorService;
        this.vectorBatchService = vectorBatchService;
    }

    public VectorSnapshot exportSnapshot() {
        List<VectorItem> copiedVectors = new ArrayList<>();

        for (VectorItem item : vectorService.getAllVectors()) {
            copiedVectors.add(copyVector(item));
        }

        return new VectorSnapshot(
                Instant.now().toString(),
                copiedVectors
        );
    }

    public SnapshotImportResponse importSnapshot(VectorSnapshot snapshot) {
        if (snapshot == null || snapshot.getVectors() == null) {
            throw new IllegalArgumentException(
                    "Snapshot and its vectors cannot be null"
            );
        }

        if (snapshot.getVectors().isEmpty()) {
            return new SnapshotImportResponse(new ArrayList<>());
        }

        List<InsertVectorRequest> requests = new ArrayList<>();
        List<Integer> importedIds = new ArrayList<>();

        for (VectorItem item : snapshot.getVectors()) {
            requests.add(toInsertRequest(item));
            importedIds.add(item.getId());
        }

        BatchInsertRequest batchRequest = new BatchInsertRequest();
        batchRequest.setVectors(requests);
        vectorBatchService.insertBatch(batchRequest);

        return new SnapshotImportResponse(importedIds);
    }

    private VectorItem copyVector(VectorItem item) {
        Map<String, String> metadata = item.getMetadata() == null
                ? new HashMap<>()
                : new HashMap<>(item.getMetadata());

        double[] embedding = item.getEmbedding() == null
                ? new double[0]
                : item.getEmbedding().clone();

        return new VectorItem(
                item.getId(),
                item.getText(),
                item.getCategory(),
                metadata,
                embedding
        );
    }

    private InsertVectorRequest toInsertRequest(VectorItem item) {
        if (item == null) {
            throw new IllegalArgumentException(
                    "Snapshot cannot contain a null vector"
            );
        }

        InsertVectorRequest request = new InsertVectorRequest();
        request.setId(item.getId());
        request.setText(item.getText());
        request.setCategory(item.getCategory());
        request.setMetadata(item.getMetadata());
        request.setEmbedding(item.getEmbedding());

        return request;
    }
}
