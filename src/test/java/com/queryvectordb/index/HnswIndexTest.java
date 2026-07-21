package com.queryvectordb.index;

import com.queryvectordb.distance.CosineDistance;
import com.queryvectordb.distance.EuclideanDistance;
import com.queryvectordb.model.SearchResult;
import com.queryvectordb.model.VectorItem;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HnswIndexTest {

    @Test
    void returnsTheClosestVectors() {
        HnswIndex index = new HnswIndex(new EuclideanDistance());

        for (int id = 0; id < 20; id++) {
            index.add(createItem(id, new double[]{id, id}));
        }

        List<SearchResult> results = index.search(
                new double[]{10.2, 10.2},
                3,
                new EuclideanDistance()
        );

        assertEquals(3, results.size());
        assertEquals(10, results.get(0).getItem().getId());
    }

    @Test
    void removesAnExistingVector() {
        HnswIndex index = new HnswIndex(new EuclideanDistance());
        index.add(createItem(1, new double[]{1.0, 1.0}));
        index.add(createItem(2, new double[]{2.0, 2.0}));

        assertTrue(index.remove(1));
        assertEquals(1, index.size());
        assertFalse(index.remove(1));
    }

    @Test
    void createsGraphLevelsAndConnections() {
        HnswIndex index = new HnswIndex(new EuclideanDistance());

        for (int id = 0; id < 10; id++) {
            index.add(createItem(id, new double[]{id, id + 1.0}));
        }

        assertTrue(index.getHighestLevel() >= 0);
        assertTrue(index.getConnectionCount(0) > 0);
    }

    @Test
    void rejectsMetricDifferentFromConstructionMetric() {
        HnswIndex index = new HnswIndex(new EuclideanDistance());
        index.add(createItem(1, new double[]{1.0, 1.0}));

        assertThrows(
                IllegalArgumentException.class,
                () -> index.search(
                        new double[]{1.0, 1.0},
                        1,
                        new CosineDistance()
                )
        );
    }

    private VectorItem createItem(int id, double[] embedding) {
        return new VectorItem(
                id,
                "Item " + id,
                "test",
                new HashMap<>(),
                embedding
        );
    }
}
