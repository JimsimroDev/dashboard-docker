package com.dashboarddocker.domain.api;

import com.dashboarddocker.domain.model.Network;

import java.util.List;

public interface INetworkServicePort {
    List<Network> listNetworks();
}