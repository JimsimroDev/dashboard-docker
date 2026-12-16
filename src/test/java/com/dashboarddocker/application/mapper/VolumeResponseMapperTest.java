package com.dashboarddocker.application.mapper;

import com.dashboarddocker.application.dto.response.VolumeResponseDto;
import com.dashboarddocker.domain.model.Volume;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class VolumeResponseMapperTest {

    @Autowired
    private IVolumeResponseMapper mapper;

    @Test
    void shouldMapVolumeToDto() {
        Volume volume = new Volume(
                "test-volume",
                "local",
                "local",
                1
        );

        VolumeResponseDto dto = mapper.toDto(volume);

        assertEquals("test-volume", dto.name());
        assertEquals("local", dto.driver());
        assertEquals("local", dto.scope());
        assertEquals(1, dto.containers());
    }

    @Test
    void shouldMapVolumeListToDtoList() {
        Volume volume1 = new Volume("vol1", "local", "local", 1);
        Volume volume2 = new Volume("vol2", "host", "local", 2);

        List<VolumeResponseDto> dtos = mapper.toDtoList(List.of(volume1, volume2));

        assertEquals(2, dtos.size());
        assertEquals("vol1", dtos.get(0).name());
        assertEquals("vol2", dtos.get(1).name());
    }
}