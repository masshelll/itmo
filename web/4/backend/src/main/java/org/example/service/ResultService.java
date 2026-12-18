package org.example.service;

import org.example.model.Coordinates;
import org.example.model.Result;
import org.example.dto.ResultHistory;
import org.example.repository.ResultRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ResultService {
    private final AreaChecker areaChecker;
    private final ResultRepository repository;

    public ResultService(AreaChecker areaChecker, ResultRepository repository) {
        this.areaChecker = areaChecker;
        this.repository = repository;
    }

    public Result check(Coordinates point, long startNs) {
        boolean hit = areaChecker.isHit(point);
        Result result = new Result(point.x(), point.y(), point.r(), hit,
                LocalDateTime.now(), System.nanoTime() - startNs);
        repository.save(result);
        return result;
    }

    public ResultHistory getHistory() {
        return repository.getHistory();
    }

    public void clear() {
        repository.clear();
    }
}
