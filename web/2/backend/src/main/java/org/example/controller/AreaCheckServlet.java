package org.example.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.filter.RequestContextFilter;
import org.example.model.Coordinates;
import org.example.model.Result;
import org.example.repository.ResultRepository;
import org.example.service.AreaChecker;
import org.example.service.RequestValidator;
import org.example.service.ResultService;

import java.io.IOException;

@WebServlet("/internal/area-check")
public class AreaCheckServlet extends HttpServlet {
    private final RequestValidator validator = new RequestValidator();
    private final ResultService results = new ResultService(new AreaChecker());
    private final ViewDispatcher views = new ViewDispatcher();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean graphPoint = "graph".equals(request.getParameter("source"));
        Coordinates point;
        try {
            point = validator.validate(request.getParameter("x"),
                    request.getParameter("y"), request.getParameter("r"), graphPoint);
        } catch (IllegalArgumentException e) {
            views.showError(request, response, e.getMessage());
            return;
        }

        ResultRepository repository = (ResultRepository) request.getAttribute(RequestContextFilter.REPOSITORY);
        long start = (Long) request.getAttribute(RequestContextFilter.START_NS);
        Result result = results.check(point, start, repository);
        views.showResult(request, response, result);
    }
}
