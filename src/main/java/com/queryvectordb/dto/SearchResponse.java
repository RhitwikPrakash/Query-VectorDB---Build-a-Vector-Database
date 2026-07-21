package com.queryvectordb.dto;

import com.queryvectordb.model.SearchResult;

import java.util.ArrayList;
import java.util.List;

public class SearchResponse {

    private List<SearchResult> results = new ArrayList<>();
    private String algorithm;
    private String distanceMetric;
    private long searchTimeNanoseconds;

    public SearchResponse() {
    }

    public SearchResponse(
            List<SearchResult> results,
            String algorithm,
            String distanceMetric,
            long searchTimeNanoseconds) {

        this.results = results;
        this.algorithm = algorithm;
        this.distanceMetric = distanceMetric;
        this.searchTimeNanoseconds = searchTimeNanoseconds;
    }

    public List<SearchResult> getResults() {
        return results;
    }

    public void setResults(List<SearchResult> results) {
        this.results = results;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public String getDistanceMetric() {
        return distanceMetric;
    }

    public void setDistanceMetric(String distanceMetric) {
        this.distanceMetric = distanceMetric;
    }

    public long getSearchTimeNanoseconds() {
        return searchTimeNanoseconds;
    }

    public void setSearchTimeNanoseconds(long searchTimeNanoseconds) {
        this.searchTimeNanoseconds = searchTimeNanoseconds;
    }
}
