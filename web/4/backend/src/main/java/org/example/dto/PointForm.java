package org.example.dto;

import java.util.List;

public record PointForm(String x, List<String> y, String r, String source) {
    public boolean fromGraph() {
        return "graph".equals(source);
    }
}
