package org.example.service;

import org.example.model.Result;
import org.example.dto.ResultHistory;
import org.example.dto.Statistics;
import org.example.repository.ResultRepository;
import org.springframework.stereotype.Service;

@Service
public class StatisticsService {
    private final ResultRepository repository;

    public StatisticsService(ResultRepository repository) {
        this.repository = repository;
    }

    public Statistics getStatistics() {
        ResultHistory history = repository.getHistory();
        long hits = history.results().stream().filter(Result::hit).count();
        return new Statistics(history.results().size(), hits, history.lastClearedAt());
    }
}
