package com.queryvectordb.dto;

import java.util.ArrayList;
import java.util.List;

public class BatchInsertRequest {

    private List<InsertVectorRequest> vectors = new ArrayList<>();

    public List<InsertVectorRequest> getVectors() {
        return vectors;
    }

    public void setVectors(List<InsertVectorRequest> vectors) {
        this.vectors = vectors;
    }
}
