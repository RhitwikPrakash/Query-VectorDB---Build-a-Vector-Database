package com.queryvectordb.dto;

public class SearchRequest {

    private double[] queryEmbedding = new double[0];
    private int limit = 5;
    private String distanceMetric = "cosine";
    private String algorithm = "brute-force";

    public double[] getQueryEmbedding() {
        return queryEmbedding;
    }

    public void setQueryEmbedding(double[] queryEmbedding) {
        this.queryEmbedding = queryEmbedding;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public String getDistanceMetric() {
        return distanceMetric;
    }

    public void setDistanceMetric(String distanceMetric) {
        this.distanceMetric = distanceMetric;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }
}
