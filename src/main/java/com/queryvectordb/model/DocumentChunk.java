package com.queryvectordb.model;

import java.io.Serial;
import java.io.Serializable;

public class DocumentChunk implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private int id;
    private String documentTitle;
    private String text;
    private int chunkIndex;
    private double[] embedding;

    public DocumentChunk() {
        this.embedding = new double[0];
    }

    public DocumentChunk(
            int id,
            String documentTitle,
            String text,
            int chunkIndex,
            double[] embedding) {

        this.id = id;
        this.documentTitle = documentTitle;
        this.text = text;
        this.chunkIndex = chunkIndex;
        this.embedding = embedding;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDocumentTitle() {
        return documentTitle;
    }

    public void setDocumentTitle(String documentTitle) {
        this.documentTitle = documentTitle;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public void setChunkIndex(int chunkIndex) {
        this.chunkIndex = chunkIndex;
    }

    public double[] getEmbedding() {
        return embedding;
    }

    public void setEmbedding(double[] embedding) {
        this.embedding = embedding;
    }
}
