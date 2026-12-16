package com.dashboarddocker.application.handler;

import com.dashboarddocker.application.dto.response.NetworkResponseDto;
import com.dashboarddocker.application.dto.response.NetworksResponseDto;
import com.dashboarddocker.application.handler.impl.NetworkHandler;
import com.dashboarddocker.application.mapper.INetworkResponseMapper;
import com.dashboarddocker.domain.api.INetworkServicePort;
import com.dashboarddocker.domain.model.Network;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NetworkHandlerTest {

    @Test
    void shouldListNetworks() {
        INetworkServicePort mockServicePort = Mockito.mock(INetworkServicePort.class);
        INetworkResponseMapper mockResponseMapper = Mockito.mock(INetworkResponseMapper.class);

        Network network = new Network(
                "network-id",
                "test-network",
                "bridge",
                "local",
                List.of()
        );

        NetworkResponseDto dto = new NetworkResponseDto(
                "network-id",
                "test-network",
                "bridge",
                "local",
                List.of()
        );

        when(mockServicePort.listNetworks()).thenReturn(List.of(network));
        when(mockResponseMapper.toDtoList(any())).thenReturn(List.of(dto));

        INetworkHandler handler = new NetworkHandler(mockServicePort, mockResponseMapper);
        NetworksResponseDto result = handler.listNetworks();

        verify(mockServicePort, times(1)).listNetworks();
        verify(mockResponseMapper, times(1)).toDtoList(List.of(network));
        assertEquals(1, result.networks().size());
        assertEquals("test-network", result.networks().get(0).name());
    }
}