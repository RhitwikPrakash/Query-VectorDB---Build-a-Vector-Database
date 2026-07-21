package com.queryvectordb.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class HnswInfoResponse {

    private int nodeCount;
    private int highestLevel;
    private Map<Integer, Integer> connectionsByLayer = new LinkedHashMap<>();

    public HnswInfoResponse() {
    }

    public HnswInfoResponse(
            int nodeCount,
            int highestLevel,
            Map<Integer, Integer> connectionsByLayer) {

        this.nodeCount = nodeCount;
        this.highestLevel = highestLevel;
        this.connectionsByLayer = connectionsByLayer;
    }

    public int getNodeCount() {
        return nodeCount;
    }

    public void setNodeCount(int nodeCount) {
        this.nodeCount = nodeCount;
    }

    public int getHighestLevel() {
        return highestLevel;
    }

    public void setHighestLevel(int highestLevel) {
        this.highestLevel = highestLevel;
    }

    public Map<Integer, Integer> getConnectionsByLayer() {
        return connectionsByLayer;
    }

    public void setConnectionsByLayer(
            Map<Integer, Integer> connectionsByLayer) {

        this.connectionsByLayer = connectionsByLayer;
    }
}
