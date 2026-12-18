package org.example.service;

import org.example.dto.PointForm;
import org.example.model.Coordinates;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Pattern;

@Component
public class RequestValidator {
    private final Pattern decimal = Pattern.compile("[+-]?(?:\\d+(?:[.,]\\d*)?|[.,]\\d+)");
    private final int minX = -3;
    private final int maxX = 5;
    private final int maxY = 4;
    private final List<Double> radii = List.of(1.0, 1.5, 2.0, 2.5, 3.0);

    public List<Double> getRadii() {
        return radii;
    }

    public List<Coordinates> validate(PointForm form) {
        double x = parse(form.x());
        double r = parse(form.r());
        if (!radii.contains(r)) {
            throw new IllegalArgumentException("Выберите радиус из предложенных значений.");
        }
        if (form.y() == null || form.y().isEmpty()) {
            throw new IllegalArgumentException("Выберите хотя бы одно значение Y.");
        }
        return form.y().stream()
                .map(this::parse)
                .distinct()
                .map(y -> validatedPoint(x, y, r, form.fromGraph()))
                .toList();
    }

    private Coordinates validatedPoint(double x, double y, double r, boolean graph) {
        if (x < minX || x > maxX) {
            throw new IllegalArgumentException("Введите X от " + minX + " до " + maxX + ".");
        }
        if (Math.abs(y) > maxY || (!graph && y != Math.floor(y))) {
            throw new IllegalArgumentException("Недопустимое значение Y.");
        }
        return new Coordinates(x, y, r);
    }

    private double parse(String text) {
        if (text == null || !decimal.matcher(text.trim()).matches()) {
            throw new IllegalArgumentException("Укажите числовые значения X, Y и R.");
        }
        return Double.parseDouble(text.trim().replace(',', '.'));
    }
}
