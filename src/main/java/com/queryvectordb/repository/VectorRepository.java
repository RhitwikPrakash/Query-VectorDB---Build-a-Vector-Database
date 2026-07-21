package com.queryvectordb.repository;

import com.queryvectordb.model.VectorItem;
import com.queryvectordb.session.ClientWorkspaceStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class VectorRepository {

    private final ClientWorkspaceStore workspaceStore;

    public VectorRepository() {
        this(new ClientWorkspaceStore());
    }

    @Autowired
    public VectorRepository(ClientWorkspaceStore workspaceStore) {
        this.workspaceStore = workspaceStore;
    }

    public synchronized VectorItem save(VectorItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Vector item cannot be null");
        }

        items().put(item.getId(), item);
        workspaceStore.saveCurrentWorkspace();
        return item;
    }

    public synchronized VectorItem findById(int id) {
        return items().get(id);
    }

    public synchronized List<VectorItem> findAll() {
        return new ArrayList<>(items().values());
    }

    public synchronized boolean deleteById(int id) {
        boolean deleted = items().remove(id) != null;

        if (deleted) {
            workspaceStore.saveCurrentWorkspace();
        }

        return deleted;
    }

    public synchronized boolean existsById(int id) {
        return items().containsKey(id);
    }

    public synchronized int size() {
        return items().size();
    }

    public ClientWorkspaceStore getWorkspaceStore() {
        return workspaceStore;
    }

    private Map<Integer, VectorItem> items() {
        return workspaceStore.currentWorkspace().getVectors();
    }
}
