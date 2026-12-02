package org.example.servlets;

import org.example.model.ResultBean;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/controller")
public class ControllerServlet extends HttpServlet {
    public static final String RESULT_BEAN_ATTRIBUTE = "resultBean";
    public static final String START_ATTRIBUTE = "requestStartNs";
    private static final String AREA_CHECK_PATH = "/internal/area-check";
    private static final String FORM_PATH = "/WEB-INF/index.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ResultBean resultBean = (ResultBean) request.getSession()
                .getAttribute(RESULT_BEAN_ATTRIBUTE);
        if (resultBean == null) {
            resultBean = new ResultBean();
            request.getSession().setAttribute(RESULT_BEAN_ATTRIBUTE, resultBean);
        }

        if (hasCoordinates(request)) {
            request.setAttribute(START_ATTRIBUTE, System.nanoTime());
            request.getRequestDispatcher(AREA_CHECK_PATH).forward(request, response);
        } else {
            request.getRequestDispatcher(FORM_PATH).forward(request, response);
        }
    }

    private boolean hasCoordinates(HttpServletRequest request) {
        return request.getParameter("x") != null
                || request.getParameter("y") != null
                || request.getParameter("r") != null;
    }
}
