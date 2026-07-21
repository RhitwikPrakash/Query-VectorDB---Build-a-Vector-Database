package com.queryvectordb.distance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DistanceMetricTest {

    private static final double TOLERANCE = 0.000001;

    @Test
    void calculatesEuclideanDistance() {
        DistanceMetric metric = new EuclideanDistance();

        double distance = metric.calculate(
                new double[]{0.0, 0.0},
                new double[]{3.0, 4.0}
        );

        assertEquals(5.0, distance, TOLERANCE);
    }

    @Test
    void calculatesCosineDistanceForSameDirection() {
        DistanceMetric metric = new CosineDistance();

        double distance = metric.calculate(
                new double[]{1.0, 2.0},
                new double[]{2.0, 4.0}
        );

        assertEquals(0.0, distance, TOLERANCE);
    }

    @Test
    void calculatesCosineDistanceForPerpendicularVectors() {
        DistanceMetric metric = new CosineDistance();

        double distance = metric.calculate(
                new double[]{1.0, 0.0},
                new double[]{0.0, 1.0}
        );

        assertEquals(1.0, distance, TOLERANCE);
    }

    @Test
    void calculatesManhattanDistance() {
        DistanceMetric metric = new ManhattanDistance();

        double distance = metric.calculate(
                new double[]{1.0, 2.0},
                new double[]{4.0, 6.0}
        );

        assertEquals(7.0, distance, TOLERANCE);
    }

    @Test
    void rejectsVectorsWithDifferentDimensions() {
        DistanceMetric metric = new EuclideanDistance();

        assertThrows(
                IllegalArgumentException.class,
                () -> metric.calculate(
                        new double[]{1.0, 2.0},
                        new double[]{1.0}
                )
        );
    }

    @Test
    void rejectsZeroVectorForCosineDistance() {
        DistanceMetric metric = new CosineDistance();

        assertThrows(
                IllegalArgumentException.class,
                () -> metric.calculate(
                        new double[]{0.0, 0.0},
                        new double[]{1.0, 1.0}
                )
        );
    }
}
