package org.example.service;

import org.example.config.RootConfig;
import org.example.model.Coordinates;
import org.example.dto.Statistics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

class ResultServiceTest {
    private final AnnotationConfigApplicationContext context =
            new AnnotationConfigApplicationContext(RootConfig.class);
    private final ResultService results = context.getBean(ResultService.class);
    private final StatisticsService statistics = context.getBean(StatisticsService.class);

    @AfterEach
    void closeContext() {
        context.close();
    }

    @ParameterizedTest
    @CsvSource({
            "-1, 2, 2, true",
        "-1.01, 1, 2, false",
        "-0.5, 2.01, 2, false",
        "0.6, 0.8, 2, true",
        "0.6, 0.81, 2, false",
        "1, 1, 2, false",
        "1, -0.5, 2, true",
        "1, -0.51, 2, false",
        "2, 0, 2, true",
        "0, -1, 2, true",
        "-1, -1, 2, false",
        "0, 0, 1, true",
        "0.75, -0.375, 1.5, true"
    })
    void checksAndSavesOneResult(double x, double y, double radius, boolean expected) {
        var result = results.check(new Coordinates(x, y, radius), System.nanoTime());
        assertEquals(expected, result.hit());
        assertEquals(1, results.getHistory().results().size());
        assertEquals(result, results.getHistory().results().get(0));
    }

    @Test
    void countsHitsAndMisses() {
        results.check(new Coordinates(0, 0, 1), System.nanoTime());
        results.check(new Coordinates(2, 2, 1), System.nanoTime());
        results.check(new Coordinates(-1, -1, 1), System.nanoTime());

        Statistics summary = statistics.getStatistics();
        assertEquals(3, summary.total());
        assertEquals(1, summary.hits());
        assertEquals(2, summary.misses());
        assertTrue(summary.lastClearedAt().isEmpty());
    }

    @Test
    void clearingResetsCountsAndPreservesClearTimeOnNextCheck() {
        results.check(new Coordinates(0, 0, 1), System.nanoTime());
        results.clear();

        Statistics empty = statistics.getStatistics();
        assertEquals(0, empty.total());
        assertEquals(0, empty.hits());
        assertEquals(0, empty.misses());
        assertTrue(empty.lastClearedAt().isPresent());

        results.check(new Coordinates(1, 0, 1), System.nanoTime());
        assertEquals(empty.lastClearedAt(), statistics.getStatistics().lastClearedAt());
        assertEquals(1, statistics.getStatistics().total());
    }
}
