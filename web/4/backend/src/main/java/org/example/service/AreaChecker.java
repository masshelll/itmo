package org.example.service;

import org.example.model.Coordinates;
import org.springframework.stereotype.Component;

@Component
public class AreaChecker {
    private final double half = 0.5;

    public boolean isHit(Coordinates point) {
        return inRectangle(point) || inQuarterCircle(point) || inTriangle(point);
    }

    private boolean inRectangle(Coordinates point) {
        return point.x() >= -point.r() * half && point.x() <= 0
                && point.y() >= 0 && point.y() <= point.r();
    }

    private boolean inQuarterCircle(Coordinates point) {
        double radius = point.r() * half;
        return point.x() >= 0 && point.y() >= 0
                && point.x() * point.x() + point.y() * point.y() <= radius * radius;
    }

    private boolean inTriangle(Coordinates point) {
        return point.x() >= 0 && point.y() <= 0
                && point.y() >= (point.x() - point.r()) * half;
    }
}
