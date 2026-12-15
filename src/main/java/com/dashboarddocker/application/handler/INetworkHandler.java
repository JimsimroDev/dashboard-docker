package com.dashboarddocker.application.handler;

import com.dashboarddocker.application.dto.response.NetworksResponseDto;

public interface INetworkHandler {
    NetworksResponseDto listNetworks();
}