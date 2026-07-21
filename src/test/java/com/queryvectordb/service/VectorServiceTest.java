package com.queryvectordb.service;

import com.queryvectordb.dto.InsertVectorRequest;
import com.queryvectordb.dto.SearchRequest;
import com.queryvectordb.dto.SearchResponse;
import com.queryvectordb.index.VectorIndexManager;
import com.queryvectordb.repository.VectorRepository;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VectorServiceTest {

    @Test
    void insertsAndSearchesWithBruteForce() {
        VectorService service = createService();
        service.insertVector(createInsertRequest(1));

        SearchResponse response = service.search(
                createSearchRequest("brute-force", "cosine")
        );

        assertEquals("brute-force", response.getAlgorithm());
        assertEquals(1, response.getResults().get(0).getItem().getId());
    }

    @Test
    void searchesWithKdTreeAndHnsw() {
        VectorService service = createService();
        service.insertVector(createInsertRequest(1));

        SearchResponse kdTreeResponse = service.search(
                createSearchRequest("kd-tree", "euclidean")
        );
        SearchResponse hnswResponse = service.search(
                createSearchRequest("hnsw", "cosine")
        );

        assertEquals("kd-tree", kdTreeResponse.getAlgorithm());
        assertEquals("hnsw", hnswResponse.getAlgorithm());
        assertEquals(1, kdTreeResponse.getResults().size());
        assertEquals(1, hnswResponse.getResults().size());
    }

    @Test
    void rejectsDuplicateVectorIds() {
        VectorService service = createService();
        service.insertVector(createInsertRequest(1));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.insertVector(createInsertRequest(1))
        );
    }

    private VectorService createService() {
        return new VectorService(
                new VectorRepository(),
                new VectorIndexManager()
        );
    }

    private InsertVectorRequest createInsertRequest(int id) {
        InsertVectorRequest request = new InsertVectorRequest();
        request.setId(id);
        request.setText("Vector " + id);
        request.setCategory("test");
        request.setMetadata(new HashMap<>());
        request.setEmbedding(new double[]{1.0, 2.0});

        return request;
    }

    private SearchRequest createSearchRequest(
            String algorithm,
            String distanceMetric) {

        SearchRequest request = new SearchRequest();
        request.setQueryEmbedding(new double[]{1.0, 2.0});
        request.setLimit(1);
        request.setAlgorithm(algorithm);
        request.setDistanceMetric(distanceMetric);

        return request;
    }
}
