package com.queryvectordb.index;

import com.queryvectordb.distance.CosineDistance;
import com.queryvectordb.distance.DistanceMetric;
import com.queryvectordb.dto.HnswInfoResponse;
import com.queryvectordb.dto.VectorStatsResponse;
import com.queryvectordb.model.SearchResult;
import com.queryvectordb.model.VectorItem;
import com.queryvectordb.session.ClientWorkspace;
import com.queryvectordb.session.ClientWorkspaceStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class VectorIndexManager {

    private final ClientWorkspaceStore workspaceStore;

    public VectorIndexManager() {
        this(new ClientWorkspaceStore());
    }

    @Autowired
    public VectorIndexManager(ClientWorkspaceStore workspaceStore) {
        this.workspaceStore = workspaceStore;
    }

    public synchronized void add(VectorItem item) {
        ClientWorkspace workspace = workspaceStore.currentWorkspace();
        BruteForceIndex bruteForceIndex =
                workspace.getVectorBruteForceIndex();
        KDTreeIndex kdTreeIndex = workspace.getVectorKdTreeIndex();
        HnswIndex hnswIndex = workspace.getVectorHnswIndex();

        try {
            bruteForceIndex.add(item);
            kdTreeIndex.add(item);
            hnswIndex.add(item);
        } catch (RuntimeException exception) {
            bruteForceIndex.remove(item.getId());
            kdTreeIndex.remove(item.getId());
            hnswIndex.remove(item.getId());
            throw exception;
        }
    }

    public synchronized boolean remove(int id) {
        ClientWorkspace workspace = workspaceStore.currentWorkspace();
        BruteForceIndex bruteForceIndex =
                workspace.getVectorBruteForceIndex();
        KDTreeIndex kdTreeIndex = workspace.getVectorKdTreeIndex();
        HnswIndex hnswIndex = workspace.getVectorHnswIndex();

        boolean removed = bruteForceIndex.remove(id);
        kdTreeIndex.remove(id);
        hnswIndex.remove(id);

        return removed;
    }

    public List<SearchResult> search(
            double[] queryEmbedding,
            int limit,
            String algorithm,
            DistanceMetric distanceMetric) {

        String selectedAlgorithm = normalizeAlgorithm(algorithm);
        ClientWorkspace workspace = workspaceStore.currentWorkspace();
        BruteForceIndex bruteForceIndex =
                workspace.getVectorBruteForceIndex();
        KDTreeIndex kdTreeIndex = workspace.getVectorKdTreeIndex();
        HnswIndex hnswIndex = workspace.getVectorHnswIndex();

        if (selectedAlgorithm.equals("brute-force")) {
            return bruteForceIndex.search(
                    queryEmbedding,
                    limit,
                    distanceMetric
            );
        }

        if (selectedAlgorithm.equals("kd-tree")) {
            return kdTreeIndex.search(
                    queryEmbedding,
                    limit,
                    distanceMetric
            );
        }

        return hnswIndex.search(
                queryEmbedding,
                limit,
                distanceMetric
        );
    }

    public String normalizeAlgorithm(String algorithm) {
        if (algorithm == null || algorithm.isBlank()) {
            return "brute-force";
        }

        if (algorithm.equalsIgnoreCase("brute-force")
                || algorithm.equalsIgnoreCase("brute")) {
            return "brute-force";
        }

        if (algorithm.equalsIgnoreCase("kd-tree")
                || algorithm.equalsIgnoreCase("kdtree")) {
            return "kd-tree";
        }

        if (algorithm.equalsIgnoreCase("hnsw")) {
            return "hnsw";
        }

        throw new IllegalArgumentException(
                "Unknown search algorithm: " + algorithm
        );
    }

    public VectorStatsResponse getStats() {
        ClientWorkspace workspace = workspaceStore.currentWorkspace();
        BruteForceIndex bruteForceIndex =
                workspace.getVectorBruteForceIndex();
        KDTreeIndex kdTreeIndex = workspace.getVectorKdTreeIndex();
        HnswIndex hnswIndex = workspace.getVectorHnswIndex();

        return new VectorStatsResponse(
                bruteForceIndex.size(),
                bruteForceIndex.size(),
                kdTreeIndex.size(),
                hnswIndex.size()
        );
    }

    public HnswInfoResponse getHnswInfo() {
        HnswIndex hnswIndex = workspaceStore.currentWorkspace()
                .getVectorHnswIndex();
        Map<Integer, Integer> connectionsByLayer = new LinkedHashMap<>();

        for (int level = 0; level <= hnswIndex.getHighestLevel(); level++) {
            connectionsByLayer.put(
                    level,
                    hnswIndex.getConnectionCount(level)
            );
        }

        return new HnswInfoResponse(
                hnswIndex.size(),
                hnswIndex.getHighestLevel(),
                connectionsByLayer
        );
    }
}
