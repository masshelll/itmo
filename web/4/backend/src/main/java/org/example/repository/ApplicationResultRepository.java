package org.example.repository;

import org.example.model.Result;
import org.example.dto.ResultHistory;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ApplicationResultRepository implements ResultRepository {

    private final List<Result> results = new ArrayList<>();
    private LocalDateTime lastClearedAt;

    @Override
    public synchronized void save(Result result) {
        results.add(result);
    }

    @Override
    public synchronized ResultHistory getHistory() {
        return new ResultHistory(results, Optional.ofNullable(lastClearedAt));
    }

    @Override
    public synchronized void clear() {
        results.clear();
        lastClearedAt = LocalDateTime.now();
    }
}
