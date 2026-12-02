package org.example.service;

public class Validator {
    private static final double MIN_X = -4;
    private static final double MAX_X = 4;
    private static final double MIN_Y = -3;
    private static final double MAX_Y = 5;
    private static final double MIN_R = 1;
    private static final double MAX_R = 4;

    public boolean isValid(double x, double y, double r, boolean graphPoint) {

        boolean validX = Double.isFinite(x) && x >= MIN_X && x <= MAX_X
                && (graphPoint || x == Math.floor(x));

        boolean validY = Double.isFinite(y) && y >= MIN_Y && y <= MAX_Y;

        boolean validR = Double.isFinite(r) && r >= MIN_R && r <= MAX_R;

        return validX && validY && validR;
    }
}
