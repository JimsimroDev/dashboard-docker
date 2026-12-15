package com.dashboarddocker.application.handler.impl;

import com.dashboarddocker.application.dto.response.ContainersResponseDto;
import com.dashboarddocker.application.dto.response.ContainerResponseDto;
import com.dashboarddocker.application.dto.response.LogEntriesResponseDto;
import com.dashboarddocker.application.mapper.IContainerResponseMapper;
import com.dashboarddocker.application.mapper.ILogEntryResponseMapper;
import com.dashboarddocker.application.handler.IContainerHandler;
import com.dashboarddocker.domain.api.IContainerServicePort;
import org.springframework.stereotype.Service;

@Service
public class ContainerHandler implements IContainerHandler {

    private final IContainerServicePort containerServicePort;
    private final IContainerResponseMapper containerResponseMapper;
    private final ILogEntryResponseMapper logEntryResponseMapper;

    public ContainerHandler(IContainerServicePort containerServicePort,
                            IContainerResponseMapper containerResponseMapper,
                            ILogEntryResponseMapper logEntryResponseMapper) {
        this.containerServicePort = containerServicePort;
        this.containerResponseMapper = containerResponseMapper;
        this.logEntryResponseMapper = logEntryResponseMapper;
    }

    @Override
    public ContainersResponseDto listContainers() {
        var containers = containerServicePort.listContainers();
        return new ContainersResponseDto(containerResponseMapper.toDtoList(containers));
    }

    @Override
    public ContainerResponseDto getContainer(String id) {
        var container = containerServicePort.getContainer(id);
        return containerResponseMapper.toDto(container);
    }

    @Override
    public LogEntriesResponseDto getContainerLogs(String id, int tail) {
        var logEntries = containerServicePort.getContainerLogs(id, tail);
        return new LogEntriesResponseDto(logEntryResponseMapper.toDtoList(logEntries));
    }
}