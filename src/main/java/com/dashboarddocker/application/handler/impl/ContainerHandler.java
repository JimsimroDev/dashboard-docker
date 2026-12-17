package com.dashboarddocker.application.handler.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.dashboarddocker.application.dto.response.ContainerResponseDto;
import com.dashboarddocker.application.dto.response.ContainersResponseDto;
import com.dashboarddocker.application.dto.response.LogEntriesResponseDto;
import com.dashboarddocker.application.handler.IContainerHandler;
import com.dashboarddocker.application.mapper.IContainerResponseMapper;
import com.dashboarddocker.application.mapper.ILogEntryResponseMapper;
import com.dashboarddocker.domain.model.Container;
import com.dashboarddocker.infrastructure.out.docker.DockerRestClient;

@Service
public class ContainerHandler implements IContainerHandler {

    private final IContainerResponseMapper containerResponseMapper;
    private final ILogEntryResponseMapper logEntryResponseMapper;
    private final DockerRestClient dockerRestClient;

    public ContainerHandler(IContainerResponseMapper containerResponseMapper,
            ILogEntryResponseMapper logEntryResponseMapper,
            DockerRestClient dockerRestClient) {
        this.containerResponseMapper = containerResponseMapper;
        this.logEntryResponseMapper = logEntryResponseMapper;
        this.dockerRestClient = dockerRestClient;
    }

    @Override
    public ContainersResponseDto listContainers() {
        try {
            List<Container> containers = dockerRestClient.listContainers();
            return new ContainersResponseDto(
                    containers.stream()
                            .map(container -> new ContainerResponseDto(
                                    container.id(),
                                    container.name(),
                                    container.image(),
                                    container.status(),
                                    container.ports(), // String now
                                    container.networks(), // String now
                                    container.createdAt()))
                            .collect(Collectors.toList()));
        } catch (Exception e) {
            throw new RuntimeException("No se pudo obtener la lista de contenedores desde Docker: " + e.getMessage(),
                    e);
        }
    }

    @Override
    public ContainerResponseDto getContainer(String id) {
        Container container = dockerRestClient.getContainer(id);
        return container == null ? null : containerResponseMapper.toDto(container);
    }

    @Override
    public LogEntriesResponseDto getContainerLogs(String id, int tail) {
        return new LogEntriesResponseDto(
                logEntryResponseMapper.toDtoList(dockerRestClient.getContainerLogs(id, tail)));
    }

    @Override
    public ContainerResponseDto startContainer(String id) {
        dockerRestClient.startContainer(id);
        // Después de iniciar, obtenemos el container actualizado
        return getContainer(id);
    }

    @Override
    public ContainerResponseDto stopContainer(String id) {
        dockerRestClient.stopContainer(id);
        // Después de detenido, obtenemos el container actualizado
        return getContainer(id);
    }

    @Override
    public ContainerResponseDto unpauseContainer(String id) {
        dockerRestClient.unpauseContainer(id);
        // Después de reanudar, obtenemos el container actualizado
        return getContainer(id);
    }
}
