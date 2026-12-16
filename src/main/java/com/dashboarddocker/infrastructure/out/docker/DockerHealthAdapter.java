package com.dashboarddocker.infrastructure.out.docker;

import com.dashboarddocker.domain.spi.IHealthPersistencePort;

public class DockerHealthAdapter implements IHealthPersistencePort {
    @Override
    public boolean isHealthy() {
        try {
            Process process = Runtime.getRuntime().exec("docker info");
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            return false;
        }
    }
}