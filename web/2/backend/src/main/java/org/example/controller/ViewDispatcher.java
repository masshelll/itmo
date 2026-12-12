package org.example.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.model.Result;

import java.io.IOException;

public class ViewDispatcher {
    private static final String FORM_PAGE = "/WEB-INF/index.jsp";
    private static final String RESULT_PAGE = "/WEB-INF/checkResults.jsp";

    public void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(FORM_PAGE).forward(request, response);
    }

    public void showResult(HttpServletRequest request, HttpServletResponse response, Result result)
            throws ServletException, IOException {
        request.setAttribute("result", result);
        request.getRequestDispatcher(RESULT_PAGE).forward(request, response);
    }

    public void showError(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        request.setAttribute("errorMessage", message);
        showForm(request, response);
    }
}
