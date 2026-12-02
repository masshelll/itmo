package org.example.model;

import java.io.Serializable;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ResultBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Result> results = new CopyOnWriteArrayList<>();

    public ResultBean() {
    }

    public void addResult(Result result) {
        results.add(result);
    }

    public List<Result> getResults() {
        return List.copyOf(results);
    }

    public String getLastRadius() {
        return results.isEmpty() ? "" : Double.toString(results.get(results.size() - 1).r());
    }
}
