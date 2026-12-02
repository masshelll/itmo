package org.example.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.Serializable;

public record Result(double x, double y, double r, boolean hit,
                     LocalDateTime time, long executionTimeNs) implements Serializable {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    public double getX() { return x; }
    public double getY() { return y; }
    public double getR() { return r; }
    public boolean isHit() { return hit; }
    public LocalDateTime getTime() { return time; }
    public String getFormattedTime() { return time.format(TIME_FORMATTER); }
    public long getExecutionTimeNs() { return executionTimeNs; }
}
