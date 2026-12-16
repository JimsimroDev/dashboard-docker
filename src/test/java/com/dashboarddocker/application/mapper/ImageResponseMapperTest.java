package com.dashboarddocker.application.mapper;

import com.dashboarddocker.application.dto.response.ImageResponseDto;
import com.dashboarddocker.domain.model.Image;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ImageResponseMapperTest {

    @Autowired
    private IImageResponseMapper mapper;

    @Test
    void shouldMapImageToDto() {
        Image image = new Image(
                "sha256:test",
                "nginx",
                "latest",
                1000000L,
                Instant.now()
        );

        ImageResponseDto dto = mapper.toDto(image);

        assertEquals("sha256:test", dto.id());
        assertEquals("nginx", dto.name());
        assertEquals("latest", dto.tag());
        assertEquals(1000000L, dto.size());
    }

    @Test
    void shouldMapImageListToDtoList() {
        Image image1 = new Image("sha256:1", "nginx", "latest", 1000L, Instant.now());
        Image image2 = new Image("sha256:2", "redis", "alpine", 2000L, Instant.now());

        List<ImageResponseDto> dtos = mapper.toDtoList(List.of(image1, image2));

        assertEquals(2, dtos.size());
        assertEquals("nginx", dtos.get(0).name());
        assertEquals("redis", dtos.get(1).name());
    }
}