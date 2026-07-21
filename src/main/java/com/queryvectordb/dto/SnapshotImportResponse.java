package com.queryvectordb.dto;

import java.util.ArrayList;
import java.util.List;

public class SnapshotImportResponse {

    private int importedCount;
    private List<Integer> importedIds = new ArrayList<>();

    public SnapshotImportResponse() {
    }

    public SnapshotImportResponse(List<Integer> importedIds) {
        this.importedIds = importedIds;
        this.importedCount = importedIds.size();
    }

    public int getImportedCount() {
        return importedCount;
    }

    public void setImportedCount(int importedCount) {
        this.importedCount = importedCount;
    }

    public List<Integer> getImportedIds() {
        return importedIds;
    }

    public void setImportedIds(List<Integer> importedIds) {
        this.importedIds = importedIds;
    }
}
