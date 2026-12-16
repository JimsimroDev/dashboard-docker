package com.dashboarddocker.integration.api;

import com.dashboarddocker.application.dto.response.VolumeResponseDto;
import com.dashboarddocker.application.dto.response.VolumesResponseDto;
import com.dashboarddocker.application.handler.IVolumeHandler;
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
class VolumeApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IVolumeHandler volumeHandler;

    @Test
    void test_R3_listVolumes_returns200_withJson() throws Exception {
        when(volumeHandler.listVolumes()).thenReturn(
                new VolumesResponseDto(List.of(
                        new VolumeResponseDto("test-volume", "local", "local", 0)
                ))
        );

        mockMvc.perform(get("/api/v1/volumes"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.volumes").isArray())
                .andExpect(jsonPath("$.volumes.length()").value(1));
    }

    @Test
    void test_R3_volume_hasAllRequiredFields() throws Exception {
        when(volumeHandler.listVolumes()).thenReturn(
                new VolumesResponseDto(List.of(
                        new VolumeResponseDto("test-volume", "local", "local", 2)
                ))
        );

        mockMvc.perform(get("/api/v1/volumes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.volumes[0].name").value("test-volume"))
                .andExpect(jsonPath("$.volumes[0].driver").value("local"))
                .andExpect(jsonPath("$.volumes[0].scope").value("local"))
                .andExpect(jsonPath("$.volumes[0].containers").value(2));
    }
}