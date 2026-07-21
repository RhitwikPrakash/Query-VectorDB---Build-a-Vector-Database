package com.queryvectordb.service;

import com.queryvectordb.dto.InsertVectorRequest;
import com.queryvectordb.dto.SnapshotImportResponse;
import com.queryvectordb.dto.VectorSnapshot;
import com.queryvectordb.index.VectorIndexManager;
import com.queryvectordb.repository.VectorRepository;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VectorSnapshotServiceTest {

    @Test
    void exportsEveryStoredVector() {
        VectorService vectorService = createVectorService();
        vectorService.insertVector(createVector(1));
        vectorService.insertVector(createVector(2));

        VectorSnapshotService snapshotService =
                createSnapshotService(vectorService);
        VectorSnapshot snapshot = snapshotService.exportSnapshot();

        assertEquals(2, snapshot.getVectorCount());
        assertEquals(2, snapshot.getVectors().size());
        assertNotNull(snapshot.getCreatedAt());
    }

    @Test
    void importsAPreviouslyExportedSnapshot() {
        VectorService sourceService = createVectorService();
        sourceService.insertVector(createVector(1));
        sourceService.insertVector(createVector(2));

        VectorSnapshot snapshot = createSnapshotService(sourceService)
                .exportSnapshot();

        VectorService targetService = createVectorService();
        VectorSnapshotService targetSnapshotService =
                createSnapshotService(targetService);

        SnapshotImportResponse response =
                targetSnapshotService.importSnapshot(snapshot);

        assertEquals(2, response.getImportedCount());
        assertEquals(2, targetService.getAllVectors().size());
        assertEquals(1, response.getImportedIds().get(0));
    }

    @Test
    void rejectsIdsThatAlreadyExistDuringImport() {
        VectorService vectorService = createVectorService();
        vectorService.insertVector(createVector(1));

        VectorSnapshot snapshot = createSnapshotService(vectorService)
                .exportSnapshot();

        assertThrows(
                IllegalArgumentException.class,
                () -> createSnapshotService(vectorService)
                        .importSnapshot(snapshot)
        );
        assertEquals(1, vectorService.getAllVectors().size());
    }

    private VectorSnapshotService createSnapshotService(
            VectorService vectorService) {

        VectorBatchService batchService =
                new VectorBatchService(vectorService);

        return new VectorSnapshotService(vectorService, batchService);
    }

    private VectorService createVectorService() {
        return new VectorService(
                new VectorRepository(),
                new VectorIndexManager()
        );
    }

    private InsertVectorRequest createVector(int id) {
        InsertVectorRequest request = new InsertVectorRequest();
        request.setId(id);
        request.setText("Vector " + id);
        request.setCategory("test");
        request.setMetadata(new HashMap<>());
        request.setEmbedding(new double[]{id, id + 1.0});

        return request;
    }
}
