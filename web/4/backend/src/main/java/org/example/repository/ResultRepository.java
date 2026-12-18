package org.example.repository;

import org.example.model.Result;
import org.example.dto.ResultHistory;

public interface ResultRepository {
    void save(Result result);

    ResultHistory getHistory();

    void clear();
}
