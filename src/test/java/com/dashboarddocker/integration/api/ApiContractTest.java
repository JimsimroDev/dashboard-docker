package com.dashboarddocker.integration.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void test_R8_1_apiV2_returns404() throws Exception {
        mockMvc.perform(get("/api/v2/containers"))
                .andExpect(status().isNotFound());
    }

    @Test
    void test_R8_2_apiAdmin_returns404() throws Exception {
        mockMvc.perform(get("/api/admin/containers"))
                .andExpect(status().isNotFound());
    }

    @Test
    void test_R8_3_actuator_returns404() throws Exception {
        mockMvc.perform(get("/actuator"))
                .andExpect(status().isNotFound());
    }

    @Test
    void test_R8_4_swaggerUi_enabledInDev() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}