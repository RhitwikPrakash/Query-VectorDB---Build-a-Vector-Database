package com.queryvectordb.index;

import com.queryvectordb.distance.DistanceMetric;
import com.queryvectordb.model.SearchResult;
import com.queryvectordb.model.VectorItem;

import java.util.List;

public interface VectorIndex {

    void add(VectorItem item);

    boolean remove(int id);

    List<SearchResult> search(
            double[] queryEmbedding,
            int limit,
            DistanceMetric distanceMetric
    );

    int size();
}
