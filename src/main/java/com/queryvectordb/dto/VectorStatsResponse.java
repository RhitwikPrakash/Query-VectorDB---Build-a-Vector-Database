package com.queryvectordb.dto;

public class VectorStatsResponse {

    private int vectorCount;
    private int bruteForceSize;
    private int kdTreeSize;
    private int hnswSize;

    public VectorStatsResponse() {
    }

    public VectorStatsResponse(
            int vectorCount,
            int bruteForceSize,
            int kdTreeSize,
            int hnswSize) {

        this.vectorCount = vectorCount;
        this.bruteForceSize = bruteForceSize;
        this.kdTreeSize = kdTreeSize;
        this.hnswSize = hnswSize;
    }

    public int getVectorCount() {
        return vectorCount;
    }

    public void setVectorCount(int vectorCount) {
        this.vectorCount = vectorCount;
    }

    public int getBruteForceSize() {
        return bruteForceSize;
    }

    public void setBruteForceSize(int bruteForceSize) {
        this.bruteForceSize = bruteForceSize;
    }

    public int getKdTreeSize() {
        return kdTreeSize;
    }

    public void setKdTreeSize(int kdTreeSize) {
        this.kdTreeSize = kdTreeSize;
    }

    public int getHnswSize() {
        return hnswSize;
    }

    public void setHnswSize(int hnswSize) {
        this.hnswSize = hnswSize;
    }
}
