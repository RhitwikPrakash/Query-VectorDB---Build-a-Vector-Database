package com.queryvectordb.controller;

import com.queryvectordb.dto.HnswInfoResponse;
import com.queryvectordb.dto.VectorStatsResponse;
import com.queryvectordb.index.VectorIndexManager;
import com.queryvectordb.model.VectorItem;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IndexControllerTest {

    @Test
    void returnsStatisticsForEveryIndex() {
        VectorIndexManager manager = createManager();
        IndexController controller = new IndexController(manager);

        VectorStatsResponse stats = controller.getStats();

        assertEquals(2, stats.getVectorCount());
        assertEquals(2, stats.getBruteForceSize());
        assertEquals(2, stats.getKdTreeSize());
        assertEquals(2, stats.getHnswSize());
    }

    @Test
    void returnsHnswGraphInformation() {
        VectorIndexManager manager = createManager();
        IndexController controller = new IndexController(manager);

        HnswInfoResponse info = controller.getHnswInfo();

        assertEquals(2, info.getNodeCount());
        assertTrue(info.getHighestLevel() >= 0);
        assertTrue(info.getConnectionsByLayer().containsKey(0));
    }

    private VectorIndexManager createManager() {
        VectorIndexManager manager = new VectorIndexManager();
        manager.add(createItem(1, new double[]{1.0, 2.0}));
        manager.add(createItem(2, new double[]{2.0, 1.0}));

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
