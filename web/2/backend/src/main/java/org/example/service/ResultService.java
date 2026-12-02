package org.example.service;

import org.example.model.Coordinates;
import org.example.model.Result;
import org.example.model.ResultBean;

import java.time.LocalDateTime;

public class ResultService {
    private final Validator validator;
    private final AreaChecker areaChecker;
    private final ResultBean resultBean;

    public ResultService(Validator validator, AreaChecker areaChecker, ResultBean resultBean) {
        this.validator = validator;
        this.areaChecker = areaChecker;
        this.resultBean = resultBean;
    }

    public boolean isValid(Coordinates coordinates, boolean graphPoint) {
        return validator.isValid(coordinates.x(), coordinates.y(), coordinates.r(), graphPoint);
    }

    public Result calculate(Coordinates coordinates, long start) {
        boolean hit = areaChecker.isHit(coordinates.x(), coordinates.y(), coordinates.r());
        Result result = new Result(coordinates.x(), coordinates.y(), coordinates.r(), hit,
                LocalDateTime.now(), System.nanoTime() - start);
        resultBean.addResult(result);
        return result;
    }

}
