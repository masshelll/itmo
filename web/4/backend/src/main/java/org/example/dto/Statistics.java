package org.example.dto;

import java.time.LocalDateTime;
import java.util.Optional;

public record Statistics(long total, long hits, Optional<LocalDateTime> lastClearedAt) {

    public long misses() {
        return total - hits;
    }
}
