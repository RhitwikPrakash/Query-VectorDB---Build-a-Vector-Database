package com.queryvectordb.service;

import com.queryvectordb.distance.CosineDistance;
import com.queryvectordb.distance.DistanceMetric;
import com.queryvectordb.distance.EuclideanDistance;
import com.queryvectordb.distance.ManhattanDistance;
import com.queryvectordb.dto.InsertVectorRequest;
import com.queryvectordb.dto.SearchRequest;
import com.queryvectordb.dto.SearchResponse;
import com.queryvectordb.index.VectorIndexManager;
import com.queryvectordb.model.SearchResult;
import com.queryvectordb.model.VectorItem;
import com.queryvectordb.repository.VectorRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class VectorService {

    private final VectorRepository vectorRepository;
    private final VectorIndexManager vectorIndexManager;

    public VectorService(
            VectorRepository vectorRepository,
            VectorIndexManager vectorIndexManager) {

        this.vectorRepository = vectorRepository;
        this.vectorIndexManager = vectorIndexManager;
    }

    public synchronized VectorItem insertVector(InsertVectorRequest request) {
        validateInsertRequest(request);

        if (vectorRepository.existsById(request.getId())) {
            throw new IllegalArgumentException(
                    "A vector with this ID already exists"
            );
        }

        Map<String, String> metadata = request.getMetadata();

        if (metadata == null) {
            metadata = new HashMap<>();
        }

        VectorItem item = new VectorItem(
                request.getId(),
                request.getText(),
                request.getCategory(),
                metadata,
                request.getEmbedding()
        );

        vectorIndexManager.add(item);
        vectorRepository.save(item);

        return item;
    }

    public List<VectorItem> getAllVectors() {
        return vectorRepository.findAll();
    }

    public VectorItem getVector(int id) {
        return vectorRepository.findById(id);
    }

    public synchronized boolean deleteVector(int id) {
        vectorIndexManager.remove(id);
        return vectorRepository.deleteById(id);
    }

    public SearchResponse search(SearchRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Search request cannot be null");
        }

        DistanceMetric distanceMetric = createDistanceMetric(
                request.getDistanceMetric()
        );

        long startTime = System.nanoTime();

        List<SearchResult> results = vectorIndexManager.search(
                request.getQueryEmbedding(),
                request.getLimit(),
                request.getAlgorithm(),
                distanceMetric
        );

        long searchTime = System.nanoTime() - startTime;

        return new SearchResponse(
                results,
                vectorIndexManager.normalizeAlgorithm(request.getAlgorithm()),
                request.getDistanceMetric(),
                searchTime
        );
    }

    private DistanceMetric createDistanceMetric(String metricName) {
        if (metricName == null || metricName.isBlank()) {
            return new CosineDistance();
        }

        if (metricName.equalsIgnoreCase("cosine")) {
            return new CosineDistance();
        }

        if (metricName.equalsIgnoreCase("euclidean")) {
            return new EuclideanDistance();
        }

        if (metricName.equalsIgnoreCase("manhattan")) {
            return new ManhattanDistance();
        }

        throw new IllegalArgumentException(
                "Unknown distance metric: " + metricName
        );
    }

    private void validateInsertRequest(InsertVectorRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Insert request cannot be null");
        }

        if (request.getId() < 0) {
            throw new IllegalArgumentException("Vector ID cannot be negative");
        }

        if (request.getText() == null || request.getText().isBlank()) {
            throw new IllegalArgumentException("Vector text cannot be empty");
        }

        if (request.getEmbedding() == null
                || request.getEmbedding().length == 0) {

            throw new IllegalArgumentException(
                    "Vector embedding cannot be null or empty"
            );
        }
    }
}
