package org.example.dto;

import org.example.model.Result;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public record ResultHistory(List<Result> results, Optional<LocalDateTime> lastClearedAt) {

    public ResultHistory {
        results = List.copyOf(results);
    }
}
