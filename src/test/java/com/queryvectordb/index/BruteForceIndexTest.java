package com.queryvectordb.index;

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

class BruteForceIndexTest {

    @Test
    void returnsTheClosestVectors() {
        BruteForceIndex index = new BruteForceIndex();

        index.add(createItem(1, new double[]{0.0, 0.0}));
        index.add(createItem(2, new double[]{2.0, 2.0}));
        index.add(createItem(3, new double[]{10.0, 10.0}));

        List<SearchResult> results = index.search(
                new double[]{1.5, 1.5},
                2,
                new EuclideanDistance()
        );

        assertEquals(2, results.size());
        assertEquals(2, results.get(0).getItem().getId());
        assertEquals(1, results.get(1).getItem().getId());
    }

    @Test
    void removesAnExistingVector() {
        BruteForceIndex index = new BruteForceIndex();
        index.add(createItem(1, new double[]{1.0, 1.0}));

        boolean removed = index.remove(1);

        assertTrue(removed);
        assertEquals(0, index.size());
        assertFalse(index.remove(1));
    }

    @Test
    void rejectsDuplicateIds() {
        BruteForceIndex index = new BruteForceIndex();
        index.add(createItem(1, new double[]{1.0, 1.0}));

        assertThrows(
                IllegalArgumentException.class,
                () -> index.add(
                        createItem(1, new double[]{2.0, 2.0})
                )
        );
    }

    @Test
    void returnsAnEmptyListWhenIndexIsEmpty() {
        BruteForceIndex index = new BruteForceIndex();

        List<SearchResult> results = index.search(
                new double[]{1.0, 1.0},
                5,
                new EuclideanDistance()
        );

        assertTrue(results.isEmpty());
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
