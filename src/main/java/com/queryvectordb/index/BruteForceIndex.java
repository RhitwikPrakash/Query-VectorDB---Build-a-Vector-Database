package com.queryvectordb.index;

import com.queryvectordb.distance.DistanceMetric;
import com.queryvectordb.model.SearchResult;
import com.queryvectordb.model.VectorItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class BruteForceIndex implements VectorIndex {

    private final List<VectorItem> items = new ArrayList<>();

    @Override
    public synchronized void add(VectorItem item) {
        validateItem(item);

        if (containsId(item.getId())) {
            throw new IllegalArgumentException(
                    "A vector with this ID already exists"
            );
        }

        items.add(item);
    }

    @Override
    public synchronized boolean remove(int id) {
        Iterator<VectorItem> iterator = items.iterator();

        while (iterator.hasNext()) {
            VectorItem item = iterator.next();

            if (item.getId() == id) {
                iterator.remove();
                return true;
            }
        }

        return false;
    }

    @Override
    public synchronized List<SearchResult> search(
            double[] queryEmbedding,
            int limit,
            DistanceMetric distanceMetric) {

        validateSearch(queryEmbedding, limit, distanceMetric);

        List<SearchResult> results = new ArrayList<>();

        for (VectorItem item : items) {
            double distance = distanceMetric.calculate(
                    queryEmbedding,
                    item.getEmbedding()
            );

            results.add(new SearchResult(item, distance));
        }

        results.sort(
                Comparator.comparingDouble(SearchResult::getDistance)
        );

        int resultCount = Math.min(limit, results.size());

        return new ArrayList<>(results.subList(0, resultCount));
    }

    @Override
    public synchronized int size() {
        return items.size();
    }

    private boolean containsId(int id) {
        for (VectorItem item : items) {
            if (item.getId() == id) {
                return true;
            }
        }

        return false;
    }

    private void validateItem(VectorItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Vector item cannot be null");
        }

        if (item.getEmbedding() == null || item.getEmbedding().length == 0) {
            throw new IllegalArgumentException(
                    "Vector embedding cannot be null or empty"
            );
        }
    }

    private void validateSearch(
            double[] queryEmbedding,
            int limit,
            DistanceMetric distanceMetric) {

        if (queryEmbedding == null || queryEmbedding.length == 0) {
            throw new IllegalArgumentException(
                    "Query embedding cannot be null or empty"
            );
        }

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Search limit must be greater than zero"
            );
        }

        if (distanceMetric == null) {
            throw new IllegalArgumentException(
                    "Distance metric cannot be null"
            );
        }
    }
}
