package com.queryvectordb.dto;

public class BenchmarkResult {

    private String algorithm;
    private long buildTimeNanoseconds;
    private long searchTimeNanoseconds;
    private int resultCount;
    private boolean supported;
    private String message;

    public BenchmarkResult() {
    }

    public BenchmarkResult(
            String algorithm,
            long buildTimeNanoseconds,
            long searchTimeNanoseconds,
            int resultCount,
            boolean supported,
            String message) {

        this.algorithm = algorithm;
        this.buildTimeNanoseconds = buildTimeNanoseconds;
        this.searchTimeNanoseconds = searchTimeNanoseconds;
        this.resultCount = resultCount;
        this.supported = supported;
        this.message = message;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public long getBuildTimeNanoseconds() {
        return buildTimeNanoseconds;
    }

    public void setBuildTimeNanoseconds(long buildTimeNanoseconds) {
        this.buildTimeNanoseconds = buildTimeNanoseconds;
    }

    public long getSearchTimeNanoseconds() {
        return searchTimeNanoseconds;
    }

    public void setSearchTimeNanoseconds(long searchTimeNanoseconds) {
        this.searchTimeNanoseconds = searchTimeNanoseconds;
    }

    public int getResultCount() {
        return resultCount;
    }

    public void setResultCount(int resultCount) {
        this.resultCount = resultCount;
    }

    public boolean isSupported() {
        return supported;
    }

    public void setSupported(boolean supported) {
        this.supported = supported;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
