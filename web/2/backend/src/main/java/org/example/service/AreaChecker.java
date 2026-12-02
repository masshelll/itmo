package org.example.service;

public class AreaChecker {
    private static final double HALF_DIVISOR = 2.0;
    private static final double TRIANGLE_SLOPE = 2.0;

    public boolean isHit(double x, double y, double r) {

        boolean circle = x <= 0 && y >= 0 && x * x + y * y <= r * r;
        boolean rectangle = x >= 0 && x <= r && y >= 0 && y <= r / HALF_DIVISOR;
        boolean triangle = x >= 0 && x <= r / HALF_DIVISOR && y >= TRIANGLE_SLOPE * x - r && y <= 0;
        return circle || rectangle || triangle;
    }
}
