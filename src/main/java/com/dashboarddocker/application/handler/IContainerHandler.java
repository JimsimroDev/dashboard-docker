package com.dashboarddocker.application.handler;

import com.dashboarddocker.application.dto.response.ContainersResponseDto;
import com.dashboarddocker.application.dto.response.ContainerResponseDto;
import com.dashboarddocker.application.dto.response.LogEntriesResponseDto;

public interface IContainerHandler {
    ContainersResponseDto listContainers();

    ContainerResponseDto getContainer(String id);

    LogEntriesResponseDto getContainerLogs(String id, int tail);

    ContainerResponseDto startContainer(String id);

    ContainerResponseDto stopContainer(String id);

    ContainerResponseDto unpauseContainer(String id);
}