package com.dashboarddocker.domain.usecase;

import com.dashboarddocker.domain.api.IVolumeServicePort;
import com.dashboarddocker.domain.model.Volume;
import com.dashboarddocker.domain.spi.IVolumePersistencePort;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VolumeUseCaseTest {

    @Test
    void shouldListVolumes() {
        IVolumePersistencePort mockPort = Mockito.mock(IVolumePersistencePort.class);

        Volume volume = new Volume(
                "test-volume",
                "local",
                "local",
                1
        );

        when(mockPort.listVolumes()).thenReturn(List.of(volume));

        IVolumeServicePort useCase = new VolumeUseCase(mockPort);
        List<Volume> volumes = useCase.listVolumes();

        verify(mockPort, times(1)).listVolumes();
        assertEquals(1, volumes.size());
        assertEquals("test-volume", volumes.get(0).name());
    }
}