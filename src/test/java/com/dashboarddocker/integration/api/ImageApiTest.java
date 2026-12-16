package com.dashboarddocker.integration.api;

import com.dashboarddocker.application.dto.response.ImageResponseDto;
import com.dashboarddocker.application.dto.response.ImagesResponseDto;
import com.dashboarddocker.application.handler.IImageHandler;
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
class ImageApiTest {

    private static final Instant CREATED_AT = Instant.parse("2026-01-01T00:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IImageHandler imageHandler;

    private static ImageResponseDto image(String id) {
        return new ImageResponseDto(id, "nginx", "latest", 1000000L, CREATED_AT);
    }

    @Test
    void test_R2_listImages_returns200_withJson() throws Exception {
        when(imageHandler.listImages()).thenReturn(
                new ImagesResponseDto(List.of(image("i1")))
        );

        mockMvc.perform(get("/api/v1/images"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.images").isArray())
                .andExpect(jsonPath("$.images.length()").value(1));
    }

    @Test
    void test_R2_image_hasAllRequiredFields() throws Exception {
        when(imageHandler.listImages()).thenReturn(
                new ImagesResponseDto(List.of(image("i1")))
        );

        mockMvc.perform(get("/api/v1/images"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.images[0].id").value("i1"))
                .andExpect(jsonPath("$.images[0].name").value("nginx"))
                .andExpect(jsonPath("$.images[0].tag").value("latest"))
                .andExpect(jsonPath("$.images[0].size").value(1000000))
                .andExpect(jsonPath("$.images[0].createdAt").isNotEmpty());
    }

    @Test
    void test_R6_getImage_existent_returns200() throws Exception {
        when(imageHandler.getImage("existent-id")).thenReturn(image("existent-id"));

        mockMvc.perform(get("/api/v1/images/existent-id"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("existent-id"))
                .andExpect(jsonPath("$.name").value("nginx"))
                .andExpect(jsonPath("$.tag").value("latest"))
                .andExpect(jsonPath("$.size").value(1000000))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());
    }
}