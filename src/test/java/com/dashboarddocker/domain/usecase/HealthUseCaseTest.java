package com.dashboarddocker.domain.usecase;

import com.dashboarddocker.domain.spi.IHealthPersistencePort;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class HealthUseCaseTest {

    @Test
    void shouldReturnOk() {
        IHealthPersistencePort mockPort = Mockito.mock(IHealthPersistencePort.class);
        when(mockPort.isHealthy()).thenReturn(true);

        HealthUseCase useCase = new HealthUseCase();
        String result = useCase.checkHealth();

        assertEquals("ok", result);
    }
}