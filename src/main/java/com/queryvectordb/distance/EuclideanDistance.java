package com.queryvectordb.distance;

public class EuclideanDistance implements DistanceMetric {

    @Override
    public double calculate(double[] vectorA, double[] vectorB) {
        validateVectors(vectorA, vectorB);

        double sum = 0.0;

        for (int i = 0; i < vectorA.length; i++) {
            double difference = vectorA[i] - vectorB[i];
            sum = sum + difference * difference;
        }

        return Math.sqrt(sum);
    }

    private void validateVectors(double[] vectorA, double[] vectorB) {
        if (vectorA == null || vectorB == null) {
            throw new IllegalArgumentException("Vectors cannot be null");
        }

        if (vectorA.length == 0 || vectorB.length == 0) {
            throw new IllegalArgumentException("Vectors cannot be empty");
        }

        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException(
                    "Vectors must have the same number of dimensions"
            );
        }
    }
}
