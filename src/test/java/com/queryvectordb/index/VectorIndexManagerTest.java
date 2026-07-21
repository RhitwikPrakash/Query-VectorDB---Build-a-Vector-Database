package com.queryvectordb.index;

import com.queryvectordb.distance.CosineDistance;
import com.queryvectordb.distance.EuclideanDistance;
import com.queryvectordb.dto.VectorStatsResponse;
import com.queryvectordb.model.SearchResult;
import com.queryvectordb.model.VectorItem;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VectorIndexManagerTest {

    @Test
    void searchesWithAllThreeAlgorithms() {
        VectorIndexManager manager = createManagerWithVectors();
        double[] query = new double[]{1.0, 1.0};

        List<SearchResult> bruteResults = manager.search(
                query,
                1,
                "brute-force",
                new EuclideanDistance()
        );
        List<SearchResult> kdTreeResults = manager.search(
                query,
                1,
                "kd-tree",
                new EuclideanDistance()
        );
        List<SearchResult> hnswResults = manager.search(
                query,
                1,
                "hnsw",
                new CosineDistance()
        );

        assertEquals(1, bruteResults.get(0).getItem().getId());
        assertEquals(1, kdTreeResults.get(0).getItem().getId());
        assertEquals(1, hnswResults.get(0).getItem().getId());
    }

    @Test
    void reportsSizesAndRemovesFromEveryIndex() {
        VectorIndexManager manager = createManagerWithVectors();

        assertTrue(manager.remove(1));

        VectorStatsResponse stats = manager.getStats();
        assertEquals(2, stats.getVectorCount());
        assertEquals(2, stats.getBruteForceSize());
        assertEquals(2, stats.getKdTreeSize());
        assertEquals(2, stats.getHnswSize());
    }

    @Test
    void rejectsUnsupportedAlgorithmAndMetricCombinations() {
        VectorIndexManager manager = createManagerWithVectors();

        assertThrows(
                IllegalArgumentException.class,
                () -> manager.search(
                        new double[]{1.0, 1.0},
                        1,
                        "kd-tree",
                        new CosineDistance()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> manager.search(
                        new double[]{1.0, 1.0},
                        1,
                        "hnsw",
                        new EuclideanDistance()
                )
        );
    }

    private VectorIndexManager createManagerWithVectors() {
        VectorIndexManager manager = new VectorIndexManager();
        manager.add(createItem(1, new double[]{1.0, 1.0}));
        manager.add(createItem(2, new double[]{5.0, 1.0}));
        manager.add(createItem(3, new double[]{1.0, 5.0}));

        return manager;
    }

    private VectorItem createItem(int id, double[] embedding) {
        return new VectorItem(
                id,
                "Vector " + id,
                "test",
                new HashMap<>(),
                embedding
        );
    }
}
