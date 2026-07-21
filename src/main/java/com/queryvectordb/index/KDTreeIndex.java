package com.queryvectordb.index;

import com.queryvectordb.distance.DistanceMetric;
import com.queryvectordb.distance.EuclideanDistance;
import com.queryvectordb.model.SearchResult;
import com.queryvectordb.model.VectorItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class KDTreeIndex implements VectorIndex {

    private final List<VectorItem> items = new ArrayList<>();
    private Node root;
    private int dimensions;

    @Override
    public synchronized void add(VectorItem item) {
        validateItem(item);

        if (containsId(item.getId())) {
            throw new IllegalArgumentException(
                    "A vector with this ID already exists"
            );
        }

        if (items.isEmpty()) {
            dimensions = item.getEmbedding().length;
        }

        if (item.getEmbedding().length != dimensions) {
            throw new IllegalArgumentException(
                    "All vectors must have the same number of dimensions"
            );
        }

        items.add(item);
        rebuildTree();
    }

    @Override
    public synchronized boolean remove(int id) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == id) {
                items.remove(i);
                rebuildTree();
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

        if (root == null) {
            return new ArrayList<>();
        }

        PriorityQueue<SearchResult> nearestResults =
                new PriorityQueue<>(
                        Comparator.comparingDouble(
                                SearchResult::getDistance
                        ).reversed()
                );

        searchNode(
                root,
                queryEmbedding,
                limit,
                distanceMetric,
                nearestResults
        );

        List<SearchResult> results = new ArrayList<>(nearestResults);
        results.sort(Comparator.comparingDouble(SearchResult::getDistance));

        return results;
    }

    @Override
    public synchronized int size() {
        return items.size();
    }

    private void rebuildTree() {
        if (items.isEmpty()) {
            root = null;
            dimensions = 0;
            return;
        }

        root = buildTree(new ArrayList<>(items), 0);
    }

    private Node buildTree(List<VectorItem> values, int depth) {
        if (values.isEmpty()) {
            return null;
        }

        int axis = depth % dimensions;

        values.sort(
                Comparator.comparingDouble(
                        item -> item.getEmbedding()[axis]
                )
        );

        int middle = values.size() / 2;
        VectorItem middleItem = values.get(middle);

        Node node = new Node(middleItem, axis);
        node.left = buildTree(
                new ArrayList<>(values.subList(0, middle)),
                depth + 1
        );
        node.right = buildTree(
                new ArrayList<>(values.subList(middle + 1, values.size())),
                depth + 1
        );

        return node;
    }

    private void searchNode(
            Node node,
            double[] queryEmbedding,
            int limit,
            DistanceMetric distanceMetric,
            PriorityQueue<SearchResult> nearestResults) {

        if (node == null) {
            return;
        }

        double distance = distanceMetric.calculate(
                queryEmbedding,
                node.item.getEmbedding()
        );

        addResult(
                new SearchResult(node.item, distance),
                limit,
                nearestResults
        );

        double difference =
                queryEmbedding[node.axis]
                        - node.item.getEmbedding()[node.axis];

        Node nearBranch;
        Node farBranch;

        if (difference < 0) {
            nearBranch = node.left;
            farBranch = node.right;
        } else {
            nearBranch = node.right;
            farBranch = node.left;
        }

        searchNode(
                nearBranch,
                queryEmbedding,
                limit,
                distanceMetric,
                nearestResults
        );

        double currentWorstDistance = nearestResults.isEmpty()
                ? Double.POSITIVE_INFINITY
                : nearestResults.peek().getDistance();

        if (nearestResults.size() < limit
                || Math.abs(difference) <= currentWorstDistance) {

            searchNode(
                    farBranch,
                    queryEmbedding,
                    limit,
                    distanceMetric,
                    nearestResults
            );
        }
    }

    private void addResult(
            SearchResult result,
            int limit,
            PriorityQueue<SearchResult> nearestResults) {

        nearestResults.add(result);

        if (nearestResults.size() > limit) {
            nearestResults.poll();
        }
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

        if (!(distanceMetric instanceof EuclideanDistance)) {
            throw new IllegalArgumentException(
                    "KD-tree search currently supports Euclidean distance only"
            );
        }

        if (queryEmbedding == null || queryEmbedding.length == 0) {
            throw new IllegalArgumentException(
                    "Query embedding cannot be null or empty"
            );
        }

        if (!items.isEmpty() && queryEmbedding.length != dimensions) {
            throw new IllegalArgumentException(
                    "Query must have the same dimensions as stored vectors"
            );
        }

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Search limit must be greater than zero"
            );
        }
    }

    private static class Node {

        private final VectorItem item;
        private final int axis;
        private Node left;
        private Node right;

        private Node(VectorItem item, int axis) {
            this.item = item;
            this.axis = axis;
        }
    }
}
