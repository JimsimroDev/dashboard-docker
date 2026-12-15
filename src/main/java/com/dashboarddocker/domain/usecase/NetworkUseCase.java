package com.dashboarddocker.domain.usecase;

import com.dashboarddocker.domain.api.INetworkServicePort;
import com.dashboarddocker.domain.model.Network;
import com.dashboarddocker.domain.spi.INetworkPersistencePort;

import java.util.List;

public class NetworkUseCase implements INetworkServicePort {

    private final INetworkPersistencePort networkPersistencePort;

    public NetworkUseCase(INetworkPersistencePort networkPersistencePort) {
        this.networkPersistencePort = networkPersistencePort;
    }

    @Override
    public List<Network> listNetworks() {
        return networkPersistencePort.listNetworks();
    }
}