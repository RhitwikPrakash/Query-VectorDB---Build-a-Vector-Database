package com.queryvectordb.dto;

import com.queryvectordb.model.VectorItem;

import java.util.ArrayList;
import java.util.List;

public class VectorSnapshot {

    private String createdAt;
    private int vectorCount;
    private List<VectorItem> vectors = new ArrayList<>();

    public VectorSnapshot() {
    }

    public VectorSnapshot(String createdAt, List<VectorItem> vectors) {
        this.createdAt = createdAt;
        this.vectors = vectors;
        this.vectorCount = vectors.size();
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public int getVectorCount() {
        return vectorCount;
    }

    public void setVectorCount(int vectorCount) {
        this.vectorCount = vectorCount;
    }

    public List<VectorItem> getVectors() {
        return vectors;
    }

    public void setVectors(List<VectorItem> vectors) {
        this.vectors = vectors;
    }
}
