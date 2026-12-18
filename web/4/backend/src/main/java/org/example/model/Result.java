package org.example.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public record Result(double x, double y, double r, boolean hit,
                     LocalDateTime time, long executionTimeNs) implements Serializable {
}
