package com.dashboarddocker.integration.api;

import com.dashboarddocker.application.dto.response.LogEntriesResponseDto;
import com.dashboarddocker.application.dto.response.LogEntryResponseDto;
import com.dashboarddocker.application.handler.IContainerHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TailValidationApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IContainerHandler containerHandler;

    private static final LogEntriesResponseDto ONE_ENTRY = new LogEntriesResponseDto(List.of(
            new LogEntryResponseDto(Instant.parse("2026-01-01T00:00:00Z"), "Log entry 1")
    ));

    @Test
    void test_R7_1_logsDefaultTail_returns200_withEntries() throws Exception {
        when(containerHandler.getContainerLogs("c1", 200)).thenReturn(ONE_ENTRY);

        mockMvc.perform(get("/api/v1/containers/c1/logs"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.entries").isArray())
                .andExpect(jsonPath("$.entries.length()").value(1));
    }

    @Test
    void test_R7_2_logsTail200_returns200() throws Exception {
        when(containerHandler.getContainerLogs("c1", 200)).thenReturn(ONE_ENTRY);

        mockMvc.perform(get("/api/v1/containers/c1/logs?tail=200"))
                .andExpect(status().isOk());
    }

    @Test
    void test_R7_3_logsTail100_returns200() throws Exception {
        when(containerHandler.getContainerLogs("c1", 100)).thenReturn(ONE_ENTRY);

        mockMvc.perform(get("/api/v1/containers/c1/logs?tail=100"))
                .andExpect(status().isOk());
    }

    @Test
    void test_R7_4_logsTailZero_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/containers/c1/logs?tail=0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void test_R7_5_logsTailNegative_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/containers/c1/logs?tail=-5"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void test_R7_6_logsTailInvalid_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/containers/c1/logs?tail=invalid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void test_R7_8_logsEntries_haveTimestampAndMessage() throws Exception {
        when(containerHandler.getContainerLogs("c1", 200)).thenReturn(ONE_ENTRY);

        mockMvc.perform(get("/api/v1/containers/c1/logs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entries[0].timestamp").isNotEmpty())
                .andExpect(jsonPath("$.entries[0].message").value("Log entry 1"));
    }
}