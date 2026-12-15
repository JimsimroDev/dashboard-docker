package com.dashboarddocker.domain.spi;

import com.dashboarddocker.domain.model.Network;

import java.util.List;

public interface INetworkPersistencePort {
    List<Network> listNetworks();
}