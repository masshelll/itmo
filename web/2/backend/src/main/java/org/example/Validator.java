package org.example;

public class Validator {
    public static boolean isValid(double x, double y, double r) {

        boolean validX = Double.isFinite(x) && x >= -3 && x <= 5;

        boolean validY = Double.isFinite(y) && y >= -4 && y <= 4 && y == Math.floor(y);

        boolean validR = Double.isFinite(r) && (r == 1 || r == 1.5 || r == 2 || r == 2.5 || r == 3);

        return validX && validY && validR;
    }
}