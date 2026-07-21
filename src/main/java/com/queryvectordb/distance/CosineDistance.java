package com.queryvectordb.distance;

public class CosineDistance implements DistanceMetric {

    @Override
    public double calculate(double[] vectorA, double[] vectorB) {
        validateVectors(vectorA, vectorB);

        double dotProduct = 0.0;
        double magnitudeA = 0.0;
        double magnitudeB = 0.0;

        for (int i = 0; i < vectorA.length; i++) {
            dotProduct = dotProduct + vectorA[i] * vectorB[i];
            magnitudeA = magnitudeA + vectorA[i] * vectorA[i];
            magnitudeB = magnitudeB + vectorB[i] * vectorB[i];
        }

        if (magnitudeA == 0.0 || magnitudeB == 0.0) {
            throw new IllegalArgumentException(
                    "Cosine distance cannot use a zero vector"
            );
        }

        double cosineSimilarity =
                dotProduct / (Math.sqrt(magnitudeA) * Math.sqrt(magnitudeB));

        cosineSimilarity = Math.max(
                -1.0,
                Math.min(1.0, cosineSimilarity)
        );

        return 1.0 - cosineSimilarity;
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
