package org.example.service;

import org.example.model.Coordinates;

import java.util.regex.Pattern;

public class RequestValidator {
    private static final Pattern DECIMAL = Pattern.compile("[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)");
    private static final String NUMBER_ERROR = "Введите числовые значения X, Y и R.";
    private static final double MIN_X = -4;
    private static final double MAX_X = 4;
    private static final double MIN_Y = -3;
    private static final double MAX_Y = 5;
    private static final double MIN_R = 1;
    private static final double MAX_R = 4;

    public Coordinates validate(String xText, String yText, String rText, boolean graphPoint) {
        double x = parseNumber(xText);
        double y = parseNumber(yText);
        double r = parseNumber(rText);

        boolean validX = Double.isFinite(x) && x >= MIN_X && x <= MAX_X
                && (graphPoint || x == Math.floor(x));
        boolean validY = Double.isFinite(y) && y >= MIN_Y && y <= MAX_Y;
        boolean validR = Double.isFinite(r) && r >= MIN_R && r <= MAX_R;
        if (!validX || !validY || !validR) {
            String xRule = graphPoint ? "X должен быть числом от -4 до 4, "
                    : "X должен быть целым числом от -4 до 4, ";
            throw new IllegalArgumentException(xRule + "Y — от -3 до 5, R — от 1 до 4.");
        }
        return new Coordinates(x, y, r);
    }

    private double parseNumber(String text) {
        if (text == null || !DECIMAL.matcher(text).matches()) {
            throw new IllegalArgumentException(NUMBER_ERROR);
        }
        return Double.parseDouble(text);
    }
}
