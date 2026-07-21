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

class KDTreeIndexTest {

    @Test
    void returnsTheClosestVectors() {
        KDTreeIndex index = new KDTreeIndex();

        index.add(createItem(1, new double[]{0.0, 0.0}));
        index.add(createItem(2, new double[]{2.0, 2.0}));
        index.add(createItem(3, new double[]{5.0, 5.0}));
        index.add(createItem(4, new double[]{10.0, 10.0}));

        List<SearchResult> results = index.search(
                new double[]{4.0, 4.0},
                2,
                new EuclideanDistance()
        );

        assertEquals(2, results.size());
        assertEquals(3, results.get(0).getItem().getId());
        assertEquals(2, results.get(1).getItem().getId());
    }

    @Test
    void removesAnExistingVector() {
        KDTreeIndex index = new KDTreeIndex();
        index.add(createItem(1, new double[]{1.0, 1.0}));

        assertTrue(index.remove(1));
        assertEquals(0, index.size());
        assertFalse(index.remove(1));
    }

    @Test
    void rejectsVectorsWithDifferentDimensions() {
        KDTreeIndex index = new KDTreeIndex();
        index.add(createItem(1, new double[]{1.0, 1.0}));

        assertThrows(
                IllegalArgumentException.class,
                () -> index.add(
                        createItem(2, new double[]{1.0, 1.0, 1.0})
                )
        );
    }

    @Test
    void rejectsUnsupportedDistanceMetric() {
        KDTreeIndex index = new KDTreeIndex();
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
