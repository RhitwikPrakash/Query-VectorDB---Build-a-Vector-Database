package com.queryvectordb.distance;

public interface DistanceMetric {

    double calculate(double[] vectorA, double[] vectorB);
}
