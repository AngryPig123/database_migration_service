package com.dms.interfaceweb.common;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.dms.common.error.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WebExceptionHandlerTest.TestPageController.class)
@Import({WebExceptionHandler.class, WebExceptionHandlerTest.TestPageController.class})
@AutoConfigureMockMvc(addFilters = false)
class WebExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldRenderErrorTemplateForUnhandledPageException() throws Exception {
        mockMvc.perform(get("/test/runtime-error"))
                .andExpect(status().isInternalServerError())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 500));
    }

    @Test
    void shouldRenderErrorTemplateForNotFoundBusinessException() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 404));
    }

    @Controller
    public static class TestPageController {

        @GetMapping("/test/runtime-error")
        String runtimeError() {
            throw new IllegalStateException("boom");
        }

        @GetMapping("/test/not-found")
        String notFound() {
            throw new ResourceNotFoundException("missing");
        }
    }
}
