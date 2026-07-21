package com.queryvectordb.model;

public class SearchResult {

    private VectorItem item;
    private double distance;

    public SearchResult() {
    }

    public SearchResult(VectorItem item, double distance) {
        this.item = item;
        this.distance = distance;
    }

    public VectorItem getItem() {
        return item;
    }

    public void setItem(VectorItem item) {
        this.item = item;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }
}
