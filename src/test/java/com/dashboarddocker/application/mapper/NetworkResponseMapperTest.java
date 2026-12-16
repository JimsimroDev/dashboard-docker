package com.dashboarddocker.application.mapper;

import com.dashboarddocker.application.dto.response.NetworkResponseDto;
import com.dashboarddocker.domain.model.Network;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class NetworkResponseMapperTest {

    @Autowired
    private INetworkResponseMapper mapper;

    @Test
    void shouldMapNetworkToDto() {
        Network network = new Network(
                "network-id",
                "test-network",
                "bridge",
                "local",
                List.of()
        );

        NetworkResponseDto dto = mapper.toDto(network);

        assertEquals("network-id", dto.id());
        assertEquals("test-network", dto.name());
        assertEquals("bridge", dto.driver());
        assertEquals("local", dto.scope());
    }

    @Test
    void shouldMapNetworkListToDtoList() {
        Network network1 = new Network("id1", "net1", "bridge", "local", List.of());
        Network network2 = new Network("id2", "net2", "overlay", "global", List.of());

        List<NetworkResponseDto> dtos = mapper.toDtoList(List.of(network1, network2));

        assertEquals(2, dtos.size());
        assertEquals("net1", dtos.get(0).name());
        assertEquals("net2", dtos.get(1).name());
    }
}