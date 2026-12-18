package org.example.controller;

import org.example.service.ResultService;
import org.example.service.StatisticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class StatisticsController {
    private final StatisticsService statistics;
    private final ResultService results;

    public StatisticsController(StatisticsService statistics, ResultService results) {
        this.statistics = statistics;
        this.results = results;
    }

    @GetMapping("/")
    public String showStatistics(Model model) {
        model.addAttribute("statistics", statistics.getStatistics());
        return "statistics";
    }

    @PostMapping("/clear")
    public String clear() {
        results.clear();
        return "redirect:/";
    }
}
