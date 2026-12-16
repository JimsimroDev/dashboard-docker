package com.dashboarddocker.integration.api;

import com.dashboarddocker.application.dto.response.NetworkResponseDto;
import com.dashboarddocker.application.dto.response.NetworksResponseDto;
import com.dashboarddocker.application.handler.INetworkHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class NetworkApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private INetworkHandler networkHandler;

    @Test
    void test_R4_listNetworks_returns200_withJson() throws Exception {
        when(networkHandler.listNetworks()).thenReturn(
                new NetworksResponseDto(List.of(
                        new NetworkResponseDto("n1", "test-network", "bridge", "local", List.of("c1"))
                ))
        );

        mockMvc.perform(get("/api/v1/networks"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.networks").isArray())
                .andExpect(jsonPath("$.networks.length()").value(1));
    }

    @Test
    void test_R4_network_hasAllRequiredFields() throws Exception {
        when(networkHandler.listNetworks()).thenReturn(
                new NetworksResponseDto(List.of(
                        new NetworkResponseDto("n1", "test-network", "bridge", "local", List.of("c1"))
                ))
        );

        mockMvc.perform(get("/api/v1/networks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.networks[0].id").value("n1"))
                .andExpect(jsonPath("$.networks[0].name").value("test-network"))
                .andExpect(jsonPath("$.networks[0].driver").value("bridge"))
                .andExpect(jsonPath("$.networks[0].scope").value("local"))
                .andExpect(jsonPath("$.networks[0].containers").isArray())
                .andExpect(jsonPath("$.networks[0].containers[0]").value("c1"));
    }
}