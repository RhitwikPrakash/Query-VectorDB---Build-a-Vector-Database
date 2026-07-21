package com.queryvectordb.dto;

import com.queryvectordb.model.VectorItem;

import java.util.ArrayList;
import java.util.List;

public class BatchInsertResponse {

    private int insertedCount;
    private List<VectorItem> vectors = new ArrayList<>();

    public BatchInsertResponse() {
    }

    public BatchInsertResponse(List<VectorItem> vectors) {
        this.vectors = vectors;
        this.insertedCount = vectors.size();
    }

    public int getInsertedCount() {
        return insertedCount;
    }

    public void setInsertedCount(int insertedCount) {
        this.insertedCount = insertedCount;
    }

    public List<VectorItem> getVectors() {
        return vectors;
    }

    public void setVectors(List<VectorItem> vectors) {
        this.vectors = vectors;
    }
}
