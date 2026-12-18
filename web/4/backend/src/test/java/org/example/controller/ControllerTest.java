package org.example.controller;

import org.example.config.RootConfig;
import org.example.config.WebConfig;
import org.example.service.StatisticsService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResourceLoader;
import org.springframework.mock.web.MockServletContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ControllerTest {
    private final AnnotationConfigWebApplicationContext root = new AnnotationConfigWebApplicationContext();
    private final AnnotationConfigWebApplicationContext web = new AnnotationConfigWebApplicationContext();
    private MockMvc mvc;
    private StatisticsService statistics;

    @BeforeEach
    void start() {
        var servletContext = new MockServletContext("src/main/webapp", new FileSystemResourceLoader());
        root.setServletContext(servletContext);
        root.register(RootConfig.class);
        root.refresh();
        web.setParent(root);
        web.setServletContext(servletContext);
        web.register(WebConfig.class);
        web.refresh();
        mvc = MockMvcBuilders.webAppContextSetup(web).build();
        statistics = root.getBean(StatisticsService.class);
    }

    @AfterEach
    void stop() {
        web.close();
        root.close();
    }

    @Test
    void rendersPagesWithoutSavingOnGet() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("statistics"));
        mvc.perform(get("/controller?x=1&y=0&r=2")).andExpect(view().name("points"));
        assertEquals(0, statistics.getStatistics().total());
    }

    @Test
    void savesOnceAndDisplaysHistory() throws Exception {
        mvc.perform(post("/points").param("x", "1").param("y", "0").param("r", "2"))
                .andExpect(redirectedUrl("/points"))
                .andExpect(request().sessionAttribute("lastRadius", 2.0));
        var page = mvc.perform(get("/points")).andReturn().getResponse().getContentAsString();
        assertTrue(page.contains("data-hit=\"true\""));
        assertEquals(1, statistics.getStatistics().hits());
    }

    @Test
    void acceptsFractionalGraphCoordinates() throws Exception {
        mvc.perform(post("/points").param("source", "graph")
                        .param("x", "0.5").param("y", "-0.5").param("r", "2"))
                .andExpect(redirectedUrl("/points"));
        assertEquals(1, statistics.getStatistics().hits());
    }

    @Test
    void invalidInputKeepsHistory() throws Exception {
        mvc.perform(post("/points").param("x", "1").param("y", "bad").param("r", "2"))
                .andExpect(status().isBadRequest()).andExpect(view().name("points"))
                .andExpect(model().attributeExists("errorMessage", "results"));
        assertEquals(0, statistics.getStatistics().total());
    }

    @Test
    void onlyPostClearsHistory() throws Exception {
        mvc.perform(post("/points").param("x", "1").param("y", "0").param("r", "2"));
        mvc.perform(get("/clear")).andExpect(status().isMethodNotAllowed());
        assertEquals(1, statistics.getStatistics().total());
        mvc.perform(post("/clear")).andExpect(redirectedUrl("/"));
        assertEquals(0, statistics.getStatistics().total());
        assertTrue(statistics.getStatistics().lastClearedAt().isPresent());
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void savesEverySelectedY() throws Exception {
        mvc.perform(post("/points").param("x", "-0,5").param("y", "-4", "1", "4").param("r", "1.5"))
                .andExpect(redirectedUrl("/points"));
        assertEquals(3, statistics.getStatistics().total());
        assertEquals(1, statistics.getStatistics().hits());
    }

    @Test
    void rejectsWholeFormIfOneValueIsInvalid() throws Exception {
        mvc.perform(post("/points").param("x", "1").param("y", "1", "1.5").param("r", "2"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/points").param("x", "1").param("r", "2"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/points").param("x", "1").param("y", "1").param("r", "1.2"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/points").param("x", "-3.1").param("y", "1").param("r", "2"))
                .andExpect(status().isBadRequest());
        assertEquals(0, statistics.getStatistics().total());
    }
}
