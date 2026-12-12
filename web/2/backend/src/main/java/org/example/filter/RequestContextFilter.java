package org.example.filter;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.example.repository.SessionResultRepository;

import java.io.IOException;

@WebFilter(urlPatterns = "/controller", dispatcherTypes = {DispatcherType.REQUEST, DispatcherType.FORWARD})
public class RequestContextFilter implements Filter {
    public static final String CONTROLLER_REQUEST = RequestContextFilter.class.getName() + ".controllerRequest";
    public static final String START_NS = RequestContextFilter.class.getName() + ".startNs";
    public static final String REPOSITORY = RequestContextFilter.class.getName() + ".repository";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        request.setAttribute(CONTROLLER_REQUEST, Boolean.TRUE);
        request.setAttribute(START_NS, System.nanoTime());
        request.setAttribute(REPOSITORY, new SessionResultRepository(httpRequest.getSession()));
        chain.doFilter(request, response);
    }
}
