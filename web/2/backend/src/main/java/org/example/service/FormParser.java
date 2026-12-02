package org.example.service;

import org.example.model.Coordinates;

import java.util.regex.Pattern;

public class FormParser {
    private static final Pattern DECIMAL = Pattern.compile("[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)");

    public Coordinates parse(String x, String y, String r) {
        if (!isDecimal(x) || !isDecimal(y) || !isDecimal(r)) {
            throw new IllegalArgumentException();
        }
        return new Coordinates(Double.parseDouble(x),
                Double.parseDouble(y), Double.parseDouble(r));
    }

    private boolean isDecimal(String value) {
        return value != null && DECIMAL.matcher(value).matches();
    }
}
