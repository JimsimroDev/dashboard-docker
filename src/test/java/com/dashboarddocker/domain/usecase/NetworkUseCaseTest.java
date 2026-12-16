package com.dashboarddocker.domain.usecase;

import com.dashboarddocker.domain.api.INetworkServicePort;
import com.dashboarddocker.domain.model.Network;
import com.dashboarddocker.domain.spi.INetworkPersistencePort;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NetworkUseCaseTest {

    @Test
    void shouldListNetworks() {
        INetworkPersistencePort mockPort = Mockito.mock(INetworkPersistencePort.class);

        Network network = new Network(
                "network-id",
                "test-network",
                "bridge",
                "local",
                List.of()
        );

        when(mockPort.listNetworks()).thenReturn(List.of(network));

        INetworkServicePort useCase = new NetworkUseCase(mockPort);
        List<Network> networks = useCase.listNetworks();

        verify(mockPort, times(1)).listNetworks();
        assertEquals(1, networks.size());
        assertEquals("test-network", networks.get(0).name());
    }
}