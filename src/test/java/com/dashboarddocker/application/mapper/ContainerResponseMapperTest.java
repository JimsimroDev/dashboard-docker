package com.dashboarddocker.application.mapper;

import com.dashboarddocker.application.dto.response.ContainerResponseDto;
import com.dashboarddocker.domain.model.Container;
import com.dashboarddocker.infrastructure.out.mapper.ContainerResponseMapper;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ContainerResponseMapperTest {

    private static IContainerResponseMapper mapper = ContainerResponseMapper.mapper();

    @Test
    void shouldMapContainerToDto() {
        Container container = new Container(
                "test-id",
                "test-container",
                "nginx:latest",
                "running",
                "8080:80",
                "bridge",
                Instant.now()
        );

        ContainerResponseDto dto = mapper.toDto(container);

        assertEquals("test-id", dto.id());
        assertEquals("test-container", dto.name());
        assertEquals("nginx:latest", dto.image());
        assertEquals("running", dto.status());
        assertEquals("8080:80", dto.ports());
        assertEquals("bridge", dto.networks());
    }

    @Test
    void shouldMapContainerListToDtoList() {
        Container container1 = new Container(
                "id1",
                "container1",
                "nginx:latest",
                "running",
                "8080:80",
                "bridge",
                Instant.now()
        );

        Container container2 = new Container(
                "id2",
                "container2",
                "redis:alpine",
                "exited",
                "",
                "",
                Instant.now()
        );

        List<ContainerResponseDto> dtos = mapper.toDtoList(List.of(container1, container2));

        assertEquals(2, dtos.size());
        assertEquals("container1", dtos.get(0).name());
        assertEquals("container2", dtos.get(1).name());
    }
}
