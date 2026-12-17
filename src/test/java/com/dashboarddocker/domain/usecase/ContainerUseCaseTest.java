package com.dashboarddocker.domain.usecase;

import com.dashboarddocker.domain.api.IContainerServicePort;
import com.dashboarddocker.domain.model.Container;
import com.dashboarddocker.domain.model.LogEntry;
import com.dashboarddocker.domain.spi.IContainerPersistencePort;
import com.dashboarddocker.domain.spi.IImagePersistencePort;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ContainerUseCaseTest {

    @Test
    void shouldListContainers() {
        IContainerPersistencePort mockContainerPort = Mockito.mock(IContainerPersistencePort.class);
        IImagePersistencePort mockImagePort = Mockito.mock(IImagePersistencePort.class);

        Container container = new Container(
                "test-id",
                "test-container",
                "nginx:latest",
                "running",
                "",
                "",
                Instant.now()
        );

        when(mockContainerPort.listContainers()).thenReturn(List.of(container));

        IContainerServicePort useCase = new ContainerUseCase(mockContainerPort, mockImagePort);
        List<Container> containers = useCase.listContainers();

        verify(mockContainerPort, times(1)).listContainers();
        assertEquals(1, containers.size());
        assertEquals("test-id", containers.get(0).id());
    }

    @Test
    void shouldGetContainerById() {
        IContainerPersistencePort mockContainerPort = Mockito.mock(IContainerPersistencePort.class);
        IImagePersistencePort mockImagePort = Mockito.mock(IImagePersistencePort.class);

        Container container = new Container(
                "test-id",
                "test-container",
                "nginx:latest",
                "running",
                "",
                "",
                Instant.now()
        );

        when(mockContainerPort.getContainer("test-id")).thenReturn(container);

        IContainerServicePort useCase = new ContainerUseCase(mockContainerPort, mockImagePort);
        Container result = useCase.getContainer("test-id");

        verify(mockContainerPort, times(1)).getContainer("test-id");
        assertNotNull(result);
        assertEquals("test-id", result.id());
    }

    @Test
    void shouldGetContainerLogs() {
        IContainerPersistencePort mockContainerPort = Mockito.mock(IContainerPersistencePort.class);
        IImagePersistencePort mockImagePort = Mockito.mock(IImagePersistencePort.class);

        LogEntry logEntry = new LogEntry(Instant.now(), "Test log");

        when(mockContainerPort.getContainerLogs("test-id", 100)).thenReturn(List.of(logEntry));

        IContainerServicePort useCase = new ContainerUseCase(mockContainerPort, mockImagePort);
        List<LogEntry> logs = useCase.getContainerLogs("test-id", 100);

        verify(mockContainerPort, times(1)).getContainerLogs("test-id", 100);
        assertEquals(1, logs.size());
        assertEquals("Test log", logs.get(0).message());
    }

    @Test
    void shouldStartContainer() {
        IContainerPersistencePort mockContainerPort = Mockito.mock(IContainerPersistencePort.class);
        IImagePersistencePort mockImagePort = Mockito.mock(IImagePersistencePort.class);

        IContainerServicePort useCase = new ContainerUseCase(mockContainerPort, mockImagePort);
        useCase.startContainer("test-id");

        verify(mockContainerPort, times(1)).startContainer("test-id");
    }

    @Test
    void shouldStopContainer() {
        IContainerPersistencePort mockContainerPort = Mockito.mock(IContainerPersistencePort.class);
        IImagePersistencePort mockImagePort = Mockito.mock(IImagePersistencePort.class);

        IContainerServicePort useCase = new ContainerUseCase(mockContainerPort, mockImagePort);
        useCase.stopContainer("test-id");

        verify(mockContainerPort, times(1)).stopContainer("test-id");
    }

    @Test
    void shouldUnpauseContainer() {
        IContainerPersistencePort mockContainerPort = Mockito.mock(IContainerPersistencePort.class);
        IImagePersistencePort mockImagePort = Mockito.mock(IImagePersistencePort.class);

        IContainerServicePort useCase = new ContainerUseCase(mockContainerPort, mockImagePort);
        useCase.unpauseContainer("test-id");

        verify(mockContainerPort, times(1)).unpauseContainer("test-id");
    }
}