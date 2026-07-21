package com.queryvectordb.service;

import com.queryvectordb.dto.BenchmarkResult;
import com.queryvectordb.dto.SearchRequest;
import com.queryvectordb.model.VectorItem;
import com.queryvectordb.repository.VectorRepository;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BenchmarkServiceTest {

    @Test
    void benchmarksAllAlgorithmsWithEuclideanDistance() {
        BenchmarkService service = createServiceWithVectors();
        SearchRequest request = createRequest("euclidean");

        List<BenchmarkResult> results = service.benchmark(request);

        assertEquals(3, results.size());
        assertEquals("brute-force", results.get(0).getAlgorithm());
        assertEquals("kd-tree", results.get(1).getAlgorithm());
        assertEquals("hnsw", results.get(2).getAlgorithm());

        for (BenchmarkResult result : results) {
            assertTrue(result.isSupported());
            assertEquals(3, result.getResultCount());
            assertTrue(result.getBuildTimeNanoseconds() >= 0);
            assertTrue(result.getSearchTimeNanoseconds() >= 0);
        }
    }

    @Test
    void marksKdTreeUnsupportedForCosineDistance() {
        BenchmarkService service = createServiceWithVectors();
        SearchRequest request = createRequest("cosine");

        List<BenchmarkResult> results = service.benchmark(request);

        assertEquals(3, results.size());
        assertFalse(results.get(1).isSupported());
        assertEquals("kd-tree", results.get(1).getAlgorithm());
    }

    private BenchmarkService createServiceWithVectors() {
        VectorRepository repository = new VectorRepository();

        for (int id = 1; id <= 20; id++) {
            repository.save(
                    new VectorItem(
                            id,
                            "Item " + id,
                            "test",
                            new HashMap<>(),
                            new double[]{id, id + 1.0}
                    )
            );
        }

        return new BenchmarkService(repository);
    }

    private SearchRequest createRequest(String metricName) {
        SearchRequest request = new SearchRequest();
        request.setQueryEmbedding(new double[]{10.0, 11.0});
        request.setLimit(3);
        request.setDistanceMetric(metricName);

        return request;
    }
}
