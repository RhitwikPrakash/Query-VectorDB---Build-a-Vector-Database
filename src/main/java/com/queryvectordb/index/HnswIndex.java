package com.queryvectordb.index;

import com.queryvectordb.distance.DistanceMetric;
import com.queryvectordb.distance.EuclideanDistance;
import com.queryvectordb.model.SearchResult;
import com.queryvectordb.model.VectorItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.Set;

public class HnswIndex implements VectorIndex {

    private static final int MAX_LEVEL = 16;

    private final Map<Integer, Node> nodes = new LinkedHashMap<>();
    private final DistanceMetric constructionMetric;
    private final int maxConnections;
    private final int efConstruction;
    private final int efSearch;
    private final Random random;

    private Node entryPoint;
    private int highestLevel = -1;
    private int dimensions;

    public HnswIndex() {
        this(new EuclideanDistance());
    }

    public HnswIndex(DistanceMetric constructionMetric) {
        this(constructionMetric, 8, 40, 20, 42L);
    }

    public HnswIndex(
            DistanceMetric constructionMetric,
            int maxConnections,
            int efConstruction,
            int efSearch,
            long randomSeed) {

        if (constructionMetric == null) {
            throw new IllegalArgumentException(
                    "Construction metric cannot be null"
            );
        }

        if (maxConnections <= 0
                || efConstruction <= 0
                || efSearch <= 0) {

            throw new IllegalArgumentException(
                    "HNSW settings must be greater than zero"
            );
        }

        this.constructionMetric = constructionMetric;
        this.maxConnections = maxConnections;
        this.efConstruction = efConstruction;
        this.efSearch = efSearch;
        this.random = new Random(randomSeed);
    }

    @Override
    public synchronized void add(VectorItem item) {
        validateItem(item);

        if (nodes.containsKey(item.getId())) {
            throw new IllegalArgumentException(
                    "A vector with this ID already exists"
            );
        }

        if (nodes.isEmpty()) {
            dimensions = item.getEmbedding().length;
        }

        if (item.getEmbedding().length != dimensions) {
            throw new IllegalArgumentException(
                    "All vectors must have the same number of dimensions"
            );
        }

        int newLevel = chooseRandomLevel();
        Node newNode = new Node(item, newLevel);
        nodes.put(item.getId(), newNode);

        if (entryPoint == null) {
            entryPoint = newNode;
            highestLevel = newLevel;
            return;
        }

        Node currentNode = entryPoint;

        for (int level = highestLevel; level > newLevel; level--) {
            currentNode = findCloserNode(
                    item.getEmbedding(),
                    currentNode,
                    level,
                    constructionMetric
            );
        }

        int firstConnectionLevel = Math.min(newLevel, highestLevel);

        for (int level = firstConnectionLevel; level >= 0; level--) {
            List<NodeDistance> candidates = searchLayer(
                    item.getEmbedding(),
                    currentNode,
                    efConstruction,
                    level,
                    constructionMetric
            );

            List<Node> selectedNodes = selectClosestNodes(
                    candidates,
                    maxConnections,
                    newNode
            );

            for (Node selectedNode : selectedNodes) {
                connectNodes(newNode, selectedNode, level);
            }

            if (!selectedNodes.isEmpty()) {
                currentNode = selectedNodes.get(0);
            }
        }

        if (newLevel > highestLevel) {
            entryPoint = newNode;
            highestLevel = newLevel;
        }
    }

    @Override
    public synchronized boolean remove(int id) {
        Node removedNode = nodes.remove(id);

        if (removedNode == null) {
            return false;
        }

        for (Node node : nodes.values()) {
            for (List<Node> neighbors : node.neighbors.values()) {
                neighbors.remove(removedNode);
            }
        }

        if (nodes.isEmpty()) {
            entryPoint = null;
            highestLevel = -1;
            dimensions = 0;
            return true;
        }

        if (removedNode == entryPoint) {
            selectNewEntryPoint();
        }

        return true;
    }

    @Override
    public synchronized List<SearchResult> search(
            double[] queryEmbedding,
            int limit,
            DistanceMetric distanceMetric) {

        validateSearch(queryEmbedding, limit, distanceMetric);

        if (entryPoint == null) {
            return new ArrayList<>();
        }

        Node currentNode = entryPoint;

        for (int level = highestLevel; level > 0; level--) {
            currentNode = findCloserNode(
                    queryEmbedding,
                    currentNode,
                    level,
                    distanceMetric
            );
        }

        int candidateCount = Math.max(limit, efSearch);

        List<NodeDistance> candidates = searchLayer(
                queryEmbedding,
                currentNode,
                candidateCount,
                0,
                distanceMetric
        );

        List<SearchResult> results = new ArrayList<>();
        int resultCount = Math.min(limit, candidates.size());

        for (int i = 0; i < resultCount; i++) {
            NodeDistance candidate = candidates.get(i);
            results.add(
                    new SearchResult(candidate.node.item, candidate.distance)
            );
        }

        return results;
    }

    @Override
    public synchronized int size() {
        return nodes.size();
    }

    public synchronized int getHighestLevel() {
        return highestLevel;
    }

    public synchronized int getConnectionCount(int level) {
        int connectionCount = 0;

        for (Node node : nodes.values()) {
            connectionCount = connectionCount
                    + node.getNeighbors(level).size();
        }

        return connectionCount / 2;
    }

    private Node findCloserNode(
            double[] queryEmbedding,
            Node startingNode,
            int level,
            DistanceMetric distanceMetric) {

        Node currentNode = startingNode;
        double currentDistance = distanceMetric.calculate(
                queryEmbedding,
                currentNode.item.getEmbedding()
        );

        boolean foundCloserNode = true;

        while (foundCloserNode) {
            foundCloserNode = false;

            for (Node neighbor : currentNode.getNeighbors(level)) {
                double neighborDistance = distanceMetric.calculate(
                        queryEmbedding,
                        neighbor.item.getEmbedding()
                );

                if (neighborDistance < currentDistance) {
                    currentNode = neighbor;
                    currentDistance = neighborDistance;
                    foundCloserNode = true;
                }
            }
        }

        return currentNode;
    }

    private List<NodeDistance> searchLayer(
            double[] queryEmbedding,
            Node startingNode,
            int candidateLimit,
            int level,
            DistanceMetric distanceMetric) {

        Comparator<NodeDistance> closestFirst =
                Comparator.comparingDouble(value -> value.distance);

        PriorityQueue<NodeDistance> candidates =
                new PriorityQueue<>(closestFirst);

        PriorityQueue<NodeDistance> bestNodes =
                new PriorityQueue<>(closestFirst.reversed());

        Set<Integer> visitedIds = new HashSet<>();

        double startingDistance = distanceMetric.calculate(
                queryEmbedding,
                startingNode.item.getEmbedding()
        );

        NodeDistance startingValue = new NodeDistance(
                startingNode,
                startingDistance
        );

        candidates.add(startingValue);
        bestNodes.add(startingValue);
        visitedIds.add(startingNode.item.getId());

        while (!candidates.isEmpty()) {
            NodeDistance currentValue = candidates.poll();
            NodeDistance worstBestValue = bestNodes.peek();

            if (bestNodes.size() >= candidateLimit
                    && worstBestValue != null
                    && currentValue.distance > worstBestValue.distance) {

                break;
            }

            for (Node neighbor : currentValue.node.getNeighbors(level)) {
                if (!visitedIds.add(neighbor.item.getId())) {
                    continue;
                }

                double neighborDistance = distanceMetric.calculate(
                        queryEmbedding,
                        neighbor.item.getEmbedding()
                );

                NodeDistance neighborValue = new NodeDistance(
                        neighbor,
                        neighborDistance
                );

                NodeDistance currentWorst = bestNodes.peek();

                if (bestNodes.size() < candidateLimit
                        || currentWorst == null
                        || neighborDistance < currentWorst.distance) {

                    candidates.add(neighborValue);
                    bestNodes.add(neighborValue);

                    if (bestNodes.size() > candidateLimit) {
                        bestNodes.poll();
                    }
                }
            }
        }

        List<NodeDistance> results = new ArrayList<>(bestNodes);
        results.sort(closestFirst);

        return results;
    }

    private List<Node> selectClosestNodes(
            List<NodeDistance> candidates,
            int limit,
            Node excludedNode) {

        List<Node> selectedNodes = new ArrayList<>();

        for (NodeDistance candidate : candidates) {
            if (candidate.node == excludedNode) {
                continue;
            }

            selectedNodes.add(candidate.node);

            if (selectedNodes.size() == limit) {
                break;
            }
        }

        return selectedNodes;
    }

    private void connectNodes(Node firstNode, Node secondNode, int level) {
        addNeighbor(firstNode, secondNode, level);
        addNeighbor(secondNode, firstNode, level);

        trimConnections(firstNode, level);
        trimConnections(secondNode, level);
    }

    private void addNeighbor(Node node, Node neighbor, int level) {
        List<Node> neighbors = node.getNeighbors(level);

        if (!neighbors.contains(neighbor)) {
            neighbors.add(neighbor);
        }
    }

    private void trimConnections(Node node, int level) {
        List<Node> neighbors = node.getNeighbors(level);

        neighbors.sort(
                Comparator.comparingDouble(
                        neighbor -> constructionMetric.calculate(
                                node.item.getEmbedding(),
                                neighbor.item.getEmbedding()
                        )
                )
        );

        while (neighbors.size() > maxConnections) {
            neighbors.remove(neighbors.size() - 1);
        }
    }

    private void selectNewEntryPoint() {
        entryPoint = null;
        highestLevel = -1;

        for (Node node : nodes.values()) {
            if (node.level > highestLevel) {
                entryPoint = node;
                highestLevel = node.level;
            }
        }
    }

    private int chooseRandomLevel() {
        int level = 0;

        while (level < MAX_LEVEL && random.nextDouble() < 0.5) {
            level++;
        }

        return level;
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

        if (!nodes.isEmpty() && queryEmbedding.length != dimensions) {
            throw new IllegalArgumentException(
                    "Query must have the same dimensions as stored vectors"
            );
        }

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Search limit must be greater than zero"
            );
        }

        if (distanceMetric == null
                || !distanceMetric.getClass().equals(
                        constructionMetric.getClass()
                )) {

            throw new IllegalArgumentException(
                    "Search must use the metric that built the HNSW graph"
            );
        }
    }

    private static class Node {

        private final VectorItem item;
        private final int level;
        private final Map<Integer, List<Node>> neighbors = new HashMap<>();

        private Node(VectorItem item, int level) {
            this.item = item;
            this.level = level;
        }

        private List<Node> getNeighbors(int requestedLevel) {
            return neighbors.computeIfAbsent(
                    requestedLevel,
                    ignored -> new ArrayList<>()
            );
        }
    }

    private static class NodeDistance {

        private final Node node;
        private final double distance;

        private NodeDistance(Node node, double distance) {
            this.node = node;
            this.distance = distance;
        }
    }
}
