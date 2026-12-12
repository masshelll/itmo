package org.example.service;

import org.example.model.Coordinates;
import org.example.model.Result;
import org.example.repository.ResultRepository;

import java.time.LocalDateTime;

public class ResultService {
    private final AreaChecker areaChecker;

    public ResultService(AreaChecker areaChecker) {
        this.areaChecker = areaChecker;
    }

    public Result check(Coordinates coordinates, long start, ResultRepository repository) {
        boolean hit = areaChecker.isHit(coordinates.x(), coordinates.y(), coordinates.r());
        Result result = new Result(coordinates.x(), coordinates.y(), coordinates.r(), hit,
                LocalDateTime.now(), System.nanoTime() - start);
        repository.save(result);
        return result;
    }
}
