package org.example;

public class AreaChecker {
    public static boolean isHit(double x, double y, double r) {

        boolean circle = x >= 0 && y >= 0 && x * x + y * y <= r * r;
        boolean rectangle = x >= -r && x <= 0 && y >= -r / 2 && y <= 0;
        boolean triangle = x >= 0 && x <= r / 2 && y >= 2 * x - r && y <= 0;
        return circle || rectangle || triangle;
    }
}