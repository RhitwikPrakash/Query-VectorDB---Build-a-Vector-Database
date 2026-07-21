package com.queryvectordb.repository;

import com.queryvectordb.model.DocumentChunk;
import com.queryvectordb.session.ClientWorkspaceStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class DocumentRepository {

    private final ClientWorkspaceStore workspaceStore;

    public DocumentRepository() {
        this(new ClientWorkspaceStore());
    }

    @Autowired
    public DocumentRepository(ClientWorkspaceStore workspaceStore) {
        this.workspaceStore = workspaceStore;
    }

    public synchronized DocumentChunk save(DocumentChunk chunk) {
        if (chunk == null) {
            throw new IllegalArgumentException("Document chunk cannot be null");
        }

        chunks().put(chunk.getId(), chunk);
        workspaceStore.saveCurrentWorkspace();
        return chunk;
    }

    public synchronized List<DocumentChunk> saveAll(
            List<DocumentChunk> documentChunks) {

        for (DocumentChunk chunk : documentChunks) {
            save(chunk);
        }

        return new ArrayList<>(documentChunks);
    }

    public synchronized DocumentChunk findById(int id) {
        return chunks().get(id);
    }

    public synchronized List<DocumentChunk> findAll() {
        return new ArrayList<>(chunks().values());
    }

    public synchronized boolean deleteById(int id) {
        boolean deleted = chunks().remove(id) != null;

        if (deleted) {
            workspaceStore.saveCurrentWorkspace();
        }

        return deleted;
    }

    public synchronized int size() {
        return chunks().size();
    }

    public ClientWorkspaceStore getWorkspaceStore() {
        return workspaceStore;
    }

    private Map<Integer, DocumentChunk> chunks() {
        return workspaceStore.currentWorkspace().getDocuments();
    }
}
