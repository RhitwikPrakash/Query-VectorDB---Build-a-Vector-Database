package com.queryvectordb.session;

import com.queryvectordb.model.DocumentChunk;
import com.queryvectordb.model.VectorItem;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ClientWorkspaceSnapshot implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final long expiresAt;
    private final List<VectorItem> vectors;
    private final List<DocumentChunk> documents;
    private final int nextDocumentId;

    public ClientWorkspaceSnapshot(
            long expiresAt,
            List<VectorItem> vectors,
            List<DocumentChunk> documents,
            int nextDocumentId) {

        this.expiresAt = expiresAt;
        this.vectors = new ArrayList<>(vectors);
        this.documents = new ArrayList<>(documents);
        this.nextDocumentId = nextDocumentId;
    }

    public long getExpiresAt() {
        return expiresAt;
    }

    public List<VectorItem> getVectors() {
        return vectors;
    }

    public List<DocumentChunk> getDocuments() {
        return documents;
    }

    public int getNextDocumentId() {
        return nextDocumentId;
    }
}
