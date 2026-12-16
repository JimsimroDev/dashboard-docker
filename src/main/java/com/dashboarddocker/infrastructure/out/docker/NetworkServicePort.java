package com.dashboarddocker.infrastructure.out.docker;

import java.util.List;

import com.dashboarddocker.domain.api.INetworkServicePort;
import com.dashboarddocker.domain.model.Network;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NetworkServicePort implements INetworkServicePort {

    private final DockerRestClient dockerRestClient;

    public NetworkServicePort(DockerRestClient dockerRestClient) {
        this.dockerRestClient = dockerRestClient;
    }

    @Override
    public List<Network> listNetworks() {
        return dockerRestClient.listNetworks();
    }
}