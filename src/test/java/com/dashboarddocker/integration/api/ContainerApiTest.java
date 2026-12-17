package com.dashboarddocker.integration.api;

import com.dashboarddocker.application.dto.response.ContainerResponseDto;
import com.dashboarddocker.application.dto.response.ContainersResponseDto;
import com.dashboarddocker.application.handler.IContainerHandler;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ContainerApiTest {

    private static final Instant CREATED_AT = Instant.parse("2026-01-01T00:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IContainerHandler containerHandler;

    private static ContainerResponseDto container(String id) {
        return new ContainerResponseDto(
                id,
                "test-container",
                "nginx:latest",
                "running",
                "8080:80/tcp",
                "bridge",
                CREATED_AT
        );
    }

    @Test
    void test_R1_listContainers_returns200_withJson() throws Exception {
        when(containerHandler.listContainers()).thenReturn(
                new ContainersResponseDto(List.of(container("c1")))
        );

        mockMvc.perform(get("/api/v1/containers"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.containers").isArray())
                .andExpect(jsonPath("$.containers.length()").value(1));
    }

    @Test
    void test_R1_container_hasAllRequiredFields() throws Exception {
        when(containerHandler.listContainers()).thenReturn(
                new ContainersResponseDto(List.of(container("c1")))
        );

        mockMvc.perform(get("/api/v1/containers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.containers[0].id").value("c1"))
                .andExpect(jsonPath("$.containers[0].name").value("test-container"))
                .andExpect(jsonPath("$.containers[0].image").value("nginx:latest"))
                .andExpect(jsonPath("$.containers[0].status").value("running"))
                .andExpect(jsonPath("$.containers[0].ports").isString())
                .andExpect(jsonPath("$.containers[0].ports").value("8080:80/tcp"))
                .andExpect(jsonPath("$.containers[0].networks").isString())
                .andExpect(jsonPath("$.containers[0].networks").value("bridge"))
                .andExpect(jsonPath("$.containers[0].createdAt").isNotEmpty());
    }

    @Test
    void test_R5_getContainer_existent_returns200() throws Exception {
        when(containerHandler.getContainer("existent-id")).thenReturn(container("existent-id"));

        mockMvc.perform(get("/api/v1/containers/existent-id"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("existent-id"))
                .andExpect(jsonPath("$.name").value("test-container"))
                .andExpect(jsonPath("$.image").value("nginx:latest"))
                .andExpect(jsonPath("$.status").value("running"))
                .andExpect(jsonPath("$.ports").isString())
                .andExpect(jsonPath("$.networks").isString())
                .andExpect(jsonPath("$.createdAt").isNotEmpty());
    }

    @Test
    void test_startContainer_returns200_withUpdatedContainer() throws Exception {
        when(containerHandler.startContainer("c1")).thenReturn(container("c1"));

        mockMvc.perform(post("/api/v1/containers/c1/start"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("c1"))
                .andExpect(jsonPath("$.name").value("test-container"))
                .andExpect(jsonPath("$.image").value("nginx:latest"))
                .andExpect(jsonPath("$.status").value("running"));
    }

    @Test
    void test_stopContainer_returns200_withUpdatedContainer() throws Exception {
        ContainerResponseDto stoppedContainer = container("c1");
        when(containerHandler.stopContainer("c1")).thenReturn(stoppedContainer);

        mockMvc.perform(post("/api/v1/containers/c1/stop"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("c1"));
    }

    @Test
    void test_unpauseContainer_returns200_withUpdatedContainer() throws Exception {
        ContainerResponseDto unpauseContainer = container("c1");
        when(containerHandler.unpauseContainer("c1")).thenReturn(unpauseContainer);

        mockMvc.perform(post("/api/v1/containers/c1/unpause"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("c1"));
    }
}
