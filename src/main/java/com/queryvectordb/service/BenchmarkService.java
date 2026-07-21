package com.queryvectordb.service;

import com.queryvectordb.distance.CosineDistance;
import com.queryvectordb.distance.DistanceMetric;
import com.queryvectordb.distance.EuclideanDistance;
import com.queryvectordb.distance.ManhattanDistance;
import com.queryvectordb.dto.BenchmarkResult;
import com.queryvectordb.dto.SearchRequest;
import com.queryvectordb.index.BruteForceIndex;
import com.queryvectordb.index.HnswIndex;
import com.queryvectordb.index.KDTreeIndex;
import com.queryvectordb.index.VectorIndex;
import com.queryvectordb.model.SearchResult;
import com.queryvectordb.model.VectorItem;
import com.queryvectordb.repository.VectorRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BenchmarkService {

    private final VectorRepository vectorRepository;

    public BenchmarkService(VectorRepository vectorRepository) {
        this.vectorRepository = vectorRepository;
    }

    public List<BenchmarkResult> benchmark(SearchRequest request) {
        validateRequest(request);

        DistanceMetric distanceMetric = createDistanceMetric(
                request.getDistanceMetric()
        );

        List<VectorItem> items = vectorRepository.findAll();
        List<BenchmarkResult> results = new ArrayList<>();

        results.add(
                runBenchmark(
                        "brute-force",
                        new BruteForceIndex(),
                        items,
                        request,
                        distanceMetric
                )
        );

        if (distanceMetric instanceof EuclideanDistance) {
            results.add(
                    runBenchmark(
                            "kd-tree",
                            new KDTreeIndex(),
                            items,
                            request,
                            distanceMetric
                    )
            );
        } else {
            results.add(
                    new BenchmarkResult(
                            "kd-tree",
                            0,
                            0,
                            0,
                            false,
                            "KD-tree currently supports Euclidean distance only"
                    )
            );
        }

        results.add(
                runBenchmark(
                        "hnsw",
                        new HnswIndex(distanceMetric),
                        items,
                        request,
                        distanceMetric
                )
        );

        return results;
    }

    private BenchmarkResult runBenchmark(
            String algorithm,
            VectorIndex index,
            List<VectorItem> items,
            SearchRequest request,
            DistanceMetric distanceMetric) {

        long buildStartTime = System.nanoTime();

        for (VectorItem item : items) {
            index.add(item);
        }

        long buildTime = System.nanoTime() - buildStartTime;
        long searchStartTime = System.nanoTime();

        List<SearchResult> searchResults = index.search(
                request.getQueryEmbedding(),
                request.getLimit(),
                distanceMetric
        );

        long searchTime = System.nanoTime() - searchStartTime;

        return new BenchmarkResult(
                algorithm,
                buildTime,
                searchTime,
                searchResults.size(),
                true,
                "Benchmark completed"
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

    private void validateRequest(SearchRequest request) {
        if (request == null) {
            throw new IllegalArgumentException(
                    "Benchmark request cannot be null"
            );
        }

        if (request.getQueryEmbedding() == null
                || request.getQueryEmbedding().length == 0) {

            throw new IllegalArgumentException(
                    "Benchmark query embedding cannot be empty"
            );
        }

        if (request.getLimit() <= 0) {
            throw new IllegalArgumentException(
                    "Benchmark limit must be greater than zero"
            );
        }
    }
}
