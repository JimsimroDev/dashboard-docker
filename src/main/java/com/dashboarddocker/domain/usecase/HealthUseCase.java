package com.dashboarddocker.domain.usecase;

import com.dashboarddocker.domain.api.IHealthServicePort;

public class HealthUseCase implements IHealthServicePort {
    @Override
    public String checkHealth() {
        return "ok";
    }
}