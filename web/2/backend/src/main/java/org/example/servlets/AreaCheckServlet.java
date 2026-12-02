package org.example.servlets;

import org.example.model.Coordinates;
import org.example.model.Result;
import org.example.model.ResultBean;
import org.example.service.AreaChecker;
import org.example.service.FormParser;
import org.example.service.ResultService;
import org.example.service.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/internal/area-check")
public class AreaCheckServlet extends HttpServlet {
    private static final String RESULT_PAGE = "/WEB-INF/checkResults.jsp";
    private static final String FORM_PAGE = "/WEB-INF/index.jsp";

    private final FormParser formParser = new FormParser();
    private final Validator validator = new Validator();
    private final AreaChecker areaChecker = new AreaChecker();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long start = (Long) request.getAttribute(ControllerServlet.START_ATTRIBUTE);
        if (start == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Coordinates coordinates;
        try {
            coordinates = formParser.parse(request.getParameter("x"),
                    request.getParameter("y"), request.getParameter("r"));
        } catch (IllegalArgumentException e) {
            showError(request, response, "Введите числовые значения X, Y и R.");
            return;
        }
        ResultBean resultBean = (ResultBean) request.getSession()
                .getAttribute(ControllerServlet.RESULT_BEAN_ATTRIBUTE);
        ResultService service = new ResultService(validator, areaChecker, resultBean);
        boolean graphPoint = "graph".equals(request.getParameter("source"));
        if (!service.isValid(coordinates, graphPoint)) {
            showError(request, response,
                    (graphPoint ? "X должен быть числом от -4 до 4, "
                            : "X должен быть целым числом от -4 до 4, ")
                            + "Y — от -3 до 5, R — от 1 до 4.");
            return;
        }

        Result result = service.calculate(coordinates, start);
        request.setAttribute("result", result);
        request.getRequestDispatcher(RESULT_PAGE).forward(request, response);
    }

    private void showError(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher(FORM_PAGE).forward(request, response);
    }
}
