package com.dashboarddocker.infrastructure.input.rest;

import com.dashboarddocker.application.dto.response.NetworksResponseDto;
import com.dashboarddocker.application.handler.INetworkHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/networks")
public class NetworkController {

    private final INetworkHandler networkHandler;

    public NetworkController(INetworkHandler networkHandler) {
        this.networkHandler = networkHandler;
    }

    @GetMapping
    @Operation(summary = "List networks", description = "Returns a list of all networks")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of networks")
    })
    public NetworksResponseDto listNetworks() {
        return networkHandler.listNetworks();
    }
}