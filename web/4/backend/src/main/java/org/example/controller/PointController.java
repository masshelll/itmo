package org.example.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.dto.PointForm;
import org.example.model.Coordinates;
import java.util.List;
import org.example.service.RequestValidator;
import org.example.service.ResultService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class PointController {
    private final ResultService results;
    private final RequestValidator validator;

    public PointController(ResultService results, RequestValidator validator) {
        this.results = results;
        this.validator = validator;
    }

    @GetMapping({"/points", "/controller"})
    public String showPoints(Model model) {
        model.addAttribute("radii", validator.getRadii());
        model.addAttribute("results", results.getHistory().results());
        return "points";
    }

    @PostMapping("/points")
    public String check(@ModelAttribute PointForm form, Model model,
                        HttpSession session, HttpServletResponse response) {
        long startNs = System.nanoTime();
        List<Coordinates> points;
        try {
            points = validator.validate(form);
        } catch (IllegalArgumentException error) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("errorMessage", error.getMessage());
            return showPoints(model);
        }

        for (Coordinates point : points) {
            results.check(point, startNs);
        }
        session.setAttribute("lastRadius", points.get(0).r());
        return "redirect:/points";
    }
}
