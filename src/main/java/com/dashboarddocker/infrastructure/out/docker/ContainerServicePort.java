package com.dashboarddocker.infrastructure.out.docker;

import java.util.List;

import com.dashboarddocker.domain.model.Container;
import com.dashboarddocker.domain.model.LogEntry;
import com.dashboarddocker.domain.spi.IContainerPersistencePort;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ContainerServicePort implements IContainerPersistencePort {

    private final DockerRestClient dockerRestClient;

    public ContainerServicePort(DockerRestClient dockerRestClient) {
        this.dockerRestClient = dockerRestClient;
    }

    @Override
    public List<Container> listContainers() {
        return dockerRestClient.listContainers();
    }

    @Override
    public Container getContainer(String id) {
        return dockerRestClient.getContainer(id);
    }

    @Override
    public List<LogEntry> getContainerLogs(String id, int tail) {
        return dockerRestClient.getContainerLogs(id, tail);
    }

    @Override
    public void startContainer(String id) {
        dockerRestClient.startContainer(id);
    }

    @Override
    public void stopContainer(String id) {
        dockerRestClient.stopContainer(id);
    }

    @Override
    public void unpauseContainer(String id) {
        dockerRestClient.unpauseContainer(id);
    }
}