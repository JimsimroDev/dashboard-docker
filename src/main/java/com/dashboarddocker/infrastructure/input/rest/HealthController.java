package com.dashboarddocker.infrastructure.input.rest;

import com.dashboarddocker.domain.api.IHealthServicePort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class HealthController {

    private final IHealthServicePort healthServicePort;

    public HealthController(IHealthServicePort healthServicePort) {
        this.healthServicePort = healthServicePort;
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Returns the health status of the service")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Service is healthy")
    })
    public String health() {
        return healthServicePort.checkHealth();
    }
}