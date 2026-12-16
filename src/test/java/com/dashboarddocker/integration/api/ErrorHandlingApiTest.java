package com.dashboarddocker.integration.api;

import com.dashboarddocker.application.handler.IContainerHandler;
import com.dashboarddocker.application.handler.IImageHandler;
import com.dashboarddocker.infrastructure.exceptionhandler.NoDataFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ErrorHandlingApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IContainerHandler containerHandler;

    @MockBean
    private IImageHandler imageHandler;

    @Test
    void test_R5_containerNotFound_returns404_withAdvisorFormat() throws Exception {
        when(containerHandler.getContainer("non-existent")).thenThrow(
                new NoDataFoundException("Container not found: non-existent")
        );

        mockMvc.perform(get("/api/v1/containers/non-existent"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Container not found: non-existent"))
                .andExpect(jsonPath("$.path").value("/api/v1/containers/non-existent"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.errors.message").value("Container not found: non-existent"));
    }

    @Test
    void test_R5_startContainerNotFound_returns404_withAdvisorFormat() throws Exception {
        when(containerHandler.startContainer("non-existent")).thenThrow(
                new NoDataFoundException("Container not found: non-existent")
        );

        mockMvc.perform(post("/api/v1/containers/non-existent/start"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Container not found: non-existent"))
                .andExpect(jsonPath("$.path").value("/api/v1/containers/non-existent/start"));
    }

    @Test
    void test_R6_imageNotFound_returns404_withAdvisorFormat() throws Exception {
        when(imageHandler.getImage("non-existent")).thenThrow(
                new NoDataFoundException("Image not found: non-existent")
        );

        mockMvc.perform(get("/api/v1/images/non-existent"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Image not found: non-existent"))
                .andExpect(jsonPath("$.path").value("/api/v1/images/non-existent"))
                .andExpect(jsonPath("$.errors.message").value("Image not found: non-existent"));
    }

    @Test
    void test_R9_1_dockerUnavailable_returns5xx() throws Exception {
        when(containerHandler.listContainers()).thenThrow(
                new IllegalStateException("Cannot connect to the Docker daemon")
        );

        mockMvc.perform(get("/api/v1/containers"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void test_R9_2_dockerUnavailable_bodyHasNoStacktrace() throws Exception {
        when(containerHandler.listContainers()).thenThrow(
                new IllegalStateException("Cannot connect to the Docker daemon")
        );

        mockMvc.perform(get("/api/v1/containers"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(not(containsString("stackTrace"))))
                .andExpect(content().string(not(containsString("trace"))))
                .andExpect(content().string(not(containsString("at com.dashboarddocker"))));
    }

    @Test
    void test_R9_3_dockerUnavailable_bodyFollowsAdvisorFormat() throws Exception {
        when(containerHandler.listContainers()).thenThrow(
                new IllegalStateException("Cannot connect to the Docker daemon")
        );

        mockMvc.perform(get("/api/v1/containers"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/api/v1/containers"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.errors").isMap());
    }
}