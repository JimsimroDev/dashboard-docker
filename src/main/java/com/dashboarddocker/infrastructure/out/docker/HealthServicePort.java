package com.dashboarddocker.infrastructure.out.docker;

import com.dashboarddocker.domain.api.IHealthServicePort;
import com.dashboarddocker.domain.spi.IHealthPersistencePort;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HealthServicePort implements IHealthServicePort, IHealthPersistencePort {

    private final DockerRestClient dockerRestClient;

    public HealthServicePort(DockerRestClient dockerRestClient) {
        this.dockerRestClient = dockerRestClient;
    }

    @Override
    public boolean isHealthy() {
        try {
            return dockerRestClient.isHealthy();
        } catch (Exception e) {
            log.debug("Docker health check failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public String checkHealth() {
        try {
            isHealthy();
            return "healthy";
        } catch (Exception e) {
            return "unhealthy: " + e.getMessage();
        }
    }
}