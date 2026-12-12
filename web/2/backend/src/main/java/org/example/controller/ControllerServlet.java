package org.example.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/controller")
public class ControllerServlet extends HttpServlet {
    private static final String AREA_CHECK_PATH = "/internal/area-check";

    private final ViewDispatcher views = new ViewDispatcher();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (hasCoordinates(request)) {
            request.getRequestDispatcher(AREA_CHECK_PATH).forward(request, response);
        } else {
            views.showForm(request, response);
        }
    }

    private boolean hasCoordinates(HttpServletRequest request) {
        return request.getParameter("x") != null
                || request.getParameter("y") != null
                || request.getParameter("r") != null;
    }
}
