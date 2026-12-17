package com.dashboarddocker.domain.usecase;

import com.dashboarddocker.domain.api.IContainerServicePort;
import com.dashboarddocker.domain.model.Container;
import com.dashboarddocker.domain.model.LogEntry;
import com.dashboarddocker.domain.spi.IContainerPersistencePort;
import com.dashboarddocker.domain.spi.IImagePersistencePort;

import java.util.List;

public class ContainerUseCase implements IContainerServicePort {

    private final IContainerPersistencePort containerPersistencePort;
    private final IImagePersistencePort imagePersistencePort;

    public ContainerUseCase(IContainerPersistencePort containerPersistencePort,
                            IImagePersistencePort imagePersistencePort) {
        this.containerPersistencePort = containerPersistencePort;
        this.imagePersistencePort = imagePersistencePort;
    }

    @Override
    public List<Container> listContainers() {
        return containerPersistencePort.listContainers();
    }

    @Override
    public Container getContainer(String id) {
        return containerPersistencePort.getContainer(id);
    }

    @Override
    public List<LogEntry> getContainerLogs(String id, int tail) {
        return containerPersistencePort.getContainerLogs(id, tail);
    }

    @Override
    public void startContainer(String id) {
        containerPersistencePort.startContainer(id);
    }

    @Override
    public void stopContainer(String id) {
        containerPersistencePort.stopContainer(id);
    }

    @Override
    public void unpauseContainer(String id) {
        containerPersistencePort.unpauseContainer(id);
    }
}