package com.dashboarddocker.application.handler.impl;

import com.dashboarddocker.application.dto.response.NetworksResponseDto;
import com.dashboarddocker.application.mapper.INetworkResponseMapper;
import com.dashboarddocker.application.handler.INetworkHandler;
import com.dashboarddocker.domain.api.INetworkServicePort;
import org.springframework.stereotype.Service;

@Service
public class NetworkHandler implements INetworkHandler {

    private final INetworkServicePort networkServicePort;
    private final INetworkResponseMapper networkResponseMapper;

    public NetworkHandler(INetworkServicePort networkServicePort,
                          INetworkResponseMapper networkResponseMapper) {
        this.networkServicePort = networkServicePort;
        this.networkResponseMapper = networkResponseMapper;
    }

    @Override
    public NetworksResponseDto listNetworks() {
        var networks = networkServicePort.listNetworks();
        return new NetworksResponseDto(networkResponseMapper.toDtoList(networks));
    }
}