package com.queryvectordb.session;

import com.queryvectordb.distance.CosineDistance;
import com.queryvectordb.index.BruteForceIndex;
import com.queryvectordb.index.HnswIndex;
import com.queryvectordb.index.KDTreeIndex;
import com.queryvectordb.model.DocumentChunk;
import com.queryvectordb.model.VectorItem;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class ClientWorkspace {

    private final long expiresAt;
    private final Map<Integer, VectorItem> vectors = new LinkedHashMap<>();
    private final Map<Integer, DocumentChunk> documents = new LinkedHashMap<>();
    private final BruteForceIndex vectorBruteForceIndex =
            new BruteForceIndex();
    private final KDTreeIndex vectorKdTreeIndex = new KDTreeIndex();
    private final HnswIndex vectorHnswIndex =
            new HnswIndex(new CosineDistance());
    private final BruteForceIndex documentBruteForceIndex =
            new BruteForceIndex();
    private final HnswIndex documentHnswIndex =
            new HnswIndex(new CosineDistance());
    private final AtomicInteger nextDocumentId = new AtomicInteger(1);

    public ClientWorkspace(long expiresAt) {
        this.expiresAt = expiresAt;
    }

    public long getExpiresAt() {
        return expiresAt;
    }

    public boolean isExpired(long currentTime) {
        return currentTime >= expiresAt;
    }

    public Map<Integer, VectorItem> getVectors() {
        return vectors;
    }

    public Map<Integer, DocumentChunk> getDocuments() {
        return documents;
    }

    public BruteForceIndex getVectorBruteForceIndex() {
        return vectorBruteForceIndex;
    }

    public KDTreeIndex getVectorKdTreeIndex() {
        return vectorKdTreeIndex;
    }

    public HnswIndex getVectorHnswIndex() {
        return vectorHnswIndex;
    }

    public BruteForceIndex getDocumentBruteForceIndex() {
        return documentBruteForceIndex;
    }

    public HnswIndex getDocumentHnswIndex() {
        return documentHnswIndex;
    }

    public int nextDocumentId() {
        return nextDocumentId.getAndIncrement();
    }

    public ClientWorkspaceSnapshot createSnapshot() {
        return new ClientWorkspaceSnapshot(
                expiresAt,
                vectors.values().stream().toList(),
                documents.values().stream().toList(),
                nextDocumentId.get()
        );
    }

    public static ClientWorkspace fromSnapshot(
            ClientWorkspaceSnapshot snapshot) {

        ClientWorkspace workspace = new ClientWorkspace(
                snapshot.getExpiresAt()
        );

        for (VectorItem item : snapshot.getVectors()) {
            workspace.vectors.put(item.getId(), item);
            workspace.vectorBruteForceIndex.add(item);
            workspace.vectorKdTreeIndex.add(item);
            workspace.vectorHnswIndex.add(item);
        }

        for (DocumentChunk chunk : snapshot.getDocuments()) {
            workspace.documents.put(chunk.getId(), chunk);
            VectorItem item = toDocumentVector(chunk);
            workspace.documentBruteForceIndex.add(item);
            workspace.documentHnswIndex.add(item);
        }

        workspace.nextDocumentId.set(Math.max(
                snapshot.getNextDocumentId(),
                workspace.documents.keySet().stream()
                        .mapToInt(Integer::intValue)
                        .max()
                        .orElse(0) + 1
        ));

        return workspace;
    }

    private static VectorItem toDocumentVector(DocumentChunk chunk) {
        Map<String, String> metadata = new LinkedHashMap<>();
        metadata.put("documentTitle", chunk.getDocumentTitle());
        metadata.put("chunkIndex", String.valueOf(chunk.getChunkIndex()));

        return new VectorItem(
                chunk.getId(),
                chunk.getText(),
                "document",
                metadata,
                chunk.getEmbedding()
        );
    }
}
