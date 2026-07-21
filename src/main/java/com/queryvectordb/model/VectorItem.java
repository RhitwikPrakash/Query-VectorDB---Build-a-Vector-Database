package com.queryvectordb.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class VectorItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private int id;
    private String text;
    private String category;
    private Map<String, String> metadata;
    private double[] embedding;

    public VectorItem() {
        this.metadata = new HashMap<>();
        this.embedding = new double[0];
    }

    public VectorItem(
            int id,
            String text,
            String category,
            Map<String, String> metadata,
            double[] embedding) {

        this.id = id;
        this.text = text;
        this.category = category;
        this.metadata = metadata;
        this.embedding = embedding;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }

    public double[] getEmbedding() {
        return embedding;
    }

    public void setEmbedding(double[] embedding) {
        this.embedding = embedding;
    }
}
