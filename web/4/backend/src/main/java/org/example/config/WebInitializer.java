package org.example.config;

import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.support.AbstractDispatcherServletInitializer;

public class WebInitializer extends AbstractDispatcherServletInitializer {

    @Override
    protected AnnotationConfigWebApplicationContext createRootApplicationContext() {
        var rootContext = new AnnotationConfigWebApplicationContext();
        rootContext.register(RootConfig.class);
        return rootContext;
    }

    @Override
    protected AnnotationConfigWebApplicationContext createServletApplicationContext() {
        var webContext = new AnnotationConfigWebApplicationContext();
        webContext.register(WebConfig.class);
        return webContext;
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }
}
