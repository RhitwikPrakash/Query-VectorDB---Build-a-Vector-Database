package com.queryvectordb.service;

import com.queryvectordb.dto.BatchInsertRequest;
import com.queryvectordb.dto.BatchInsertResponse;
import com.queryvectordb.dto.InsertVectorRequest;
import com.queryvectordb.index.VectorIndexManager;
import com.queryvectordb.repository.VectorRepository;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VectorBatchServiceTest {

    @Test
    void insertsEveryVectorInTheBatch() {
        VectorService vectorService = createVectorService();
        VectorBatchService batchService =
                new VectorBatchService(vectorService);

        BatchInsertRequest request = new BatchInsertRequest();
        request.setVectors(List.of(
                createVector(1, new double[]{1.0, 2.0}),
                createVector(2, new double[]{2.0, 1.0})
        ));

        BatchInsertResponse response = batchService.insertBatch(request);

        assertEquals(2, response.getInsertedCount());
        assertEquals(2, response.getVectors().size());
        assertEquals(2, vectorService.getAllVectors().size());
    }

    @Test
    void rejectsDuplicateIdsBeforeInsertingAnything() {
        VectorService vectorService = createVectorService();
        VectorBatchService batchService =
                new VectorBatchService(vectorService);

        BatchInsertRequest request = new BatchInsertRequest();
        request.setVectors(List.of(
                createVector(1, new double[]{1.0, 2.0}),
                createVector(1, new double[]{2.0, 1.0})
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> batchService.insertBatch(request)
        );
        assertEquals(0, vectorService.getAllVectors().size());
    }

    @Test
    void rejectsAnIdThatIsAlreadyStored() {
        VectorService vectorService = createVectorService();
        vectorService.insertVector(
                createVector(1, new double[]{1.0, 2.0})
        );

        VectorBatchService batchService =
                new VectorBatchService(vectorService);
        BatchInsertRequest request = new BatchInsertRequest();
        request.setVectors(List.of(
                createVector(1, new double[]{2.0, 1.0})
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> batchService.insertBatch(request)
        );
        assertEquals(1, vectorService.getAllVectors().size());
    }

    private VectorService createVectorService() {
        return new VectorService(
                new VectorRepository(),
                new VectorIndexManager()
        );
    }

    private InsertVectorRequest createVector(
            int id,
            double[] embedding) {

        InsertVectorRequest request = new InsertVectorRequest();
        request.setId(id);
        request.setText("Vector " + id);
        request.setCategory("test");
        request.setMetadata(new HashMap<>());
        request.setEmbedding(embedding);

        return request;
    }
}
