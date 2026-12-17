package com.dashboarddocker.application.handler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dashboarddocker.application.dto.response.ContainerResponseDto;
import com.dashboarddocker.application.dto.response.ContainersResponseDto;
import com.dashboarddocker.application.dto.response.LogEntriesResponseDto;
import com.dashboarddocker.application.dto.response.LogEntryResponseDto;
import com.dashboarddocker.application.mapper.IContainerResponseMapper;
import com.dashboarddocker.application.mapper.ILogEntryResponseMapper;
import com.dashboarddocker.application.handler.impl.ContainerHandler;
import com.dashboarddocker.domain.model.Container;
import com.dashboarddocker.domain.model.LogEntry;
import com.dashboarddocker.infrastructure.out.docker.DockerRestClient;

@ExtendWith(MockitoExtension.class)
class ContainerHandlerTest {

    @Mock
    private IContainerResponseMapper containerResponseMapper;

    @Mock
    private ILogEntryResponseMapper logEntryResponseMapper;

    @Mock
    private DockerRestClient dockerRestClient;

    @InjectMocks
    private ContainerHandler containerHandler;

    @Test
    void getContainerDelegatesToDockerClientAndMapsResponse() {
        Container container = new Container("id", "web", "nginx", "running", "80/tcp", "bridge", Instant.EPOCH);
        ContainerResponseDto expected = new ContainerResponseDto(
                "id", "web", "nginx", "running", "80/tcp", "bridge", Instant.EPOCH);
        when(dockerRestClient.getContainer("id")).thenReturn(container);
        when(containerResponseMapper.toDto(container)).thenReturn(expected);

        ContainerResponseDto result = containerHandler.getContainer("id");

        assertThat(result).isEqualTo(expected);
        verify(dockerRestClient).getContainer("id");
        verify(containerResponseMapper).toDto(container);
    }

    @Test
    void getContainerLogsDelegatesAndMapsEntries() {
        List<LogEntry> logs = List.of(new LogEntry(Instant.EPOCH, "started"));
        List<LogEntryResponseDto> mappedLogs = List.of(new LogEntryResponseDto(Instant.EPOCH, "started"));
        when(dockerRestClient.getContainerLogs("id", 20)).thenReturn(logs);
        when(logEntryResponseMapper.toDtoList(logs)).thenReturn(mappedLogs);

        LogEntriesResponseDto result = containerHandler.getContainerLogs("id", 20);

        assertThat(result.entries()).containsExactlyElementsOf(mappedLogs);
        verify(dockerRestClient).getContainerLogs("id", 20);
        verify(logEntryResponseMapper).toDtoList(logs);
    }

    @Test
    void startContainerDelegatesToDockerClientThenReturnsUpdatedContainer() {
        Container container = new Container("id", "web", "nginx", "running", "80/tcp", "bridge", Instant.EPOCH);
        ContainerResponseDto expected = new ContainerResponseDto(
                "id", "web", "nginx", "running", "80/tcp", "bridge", Instant.EPOCH);
        when(dockerRestClient.getContainer("id")).thenReturn(container);
        when(containerResponseMapper.toDto(container)).thenReturn(expected);

        ContainerResponseDto result = containerHandler.startContainer("id");

        assertThat(result).isEqualTo(expected);
        InOrder inOrder = inOrder(dockerRestClient, containerResponseMapper);
        inOrder.verify(dockerRestClient).startContainer("id");
        inOrder.verify(dockerRestClient).getContainer("id");
        inOrder.verify(containerResponseMapper).toDto(container);
    }

    @Test
    void stopContainerDelegatesToDockerClientThenReturnsUpdatedContainer() {
        Container container = new Container("id", "web", "nginx", "stopped", "80/tcp", "bridge", Instant.EPOCH);
        ContainerResponseDto expected = new ContainerResponseDto(
                "id", "web", "nginx", "stopped", "80/tcp", "bridge", Instant.EPOCH);
        when(dockerRestClient.getContainer("id")).thenReturn(container);
        when(containerResponseMapper.toDto(container)).thenReturn(expected);

        ContainerResponseDto result = containerHandler.stopContainer("id");

        assertThat(result).isEqualTo(expected);
        InOrder inOrder = inOrder(dockerRestClient, containerResponseMapper);
        inOrder.verify(dockerRestClient).stopContainer("id");
        inOrder.verify(dockerRestClient).getContainer("id");
        inOrder.verify(containerResponseMapper).toDto(container);
    }

    @Test
    void unpauseContainerDelegatesToDockerClientThenReturnsUpdatedContainer() {
        Container container = new Container("id", "web", "nginx", "running", "80/tcp", "bridge", Instant.EPOCH);
        ContainerResponseDto expected = new ContainerResponseDto(
                "id", "web", "nginx", "running", "80/tcp", "bridge", Instant.EPOCH);
        when(dockerRestClient.getContainer("id")).thenReturn(container);
        when(containerResponseMapper.toDto(container)).thenReturn(expected);

        ContainerResponseDto result = containerHandler.unpauseContainer("id");

        assertThat(result).isEqualTo(expected);
        InOrder inOrder = inOrder(dockerRestClient, containerResponseMapper);
        inOrder.verify(dockerRestClient).unpauseContainer("id");
        inOrder.verify(dockerRestClient).getContainer("id");
        inOrder.verify(containerResponseMapper).toDto(container);
    }

    @Test
    void listContainersDelegatesToDockerClientAndMapsResponse() {
        List<Container> containers = List.of(
                new Container("c1", "web", "nginx", "running", "80/tcp", "bridge", Instant.EPOCH),
                new Container("c2", "api", "node", "stopped", "", "bridge", Instant.EPOCH)
        );
        when(dockerRestClient.listContainers()).thenReturn(containers);

        ContainersResponseDto result = containerHandler.listContainers();

        assertThat(result.containers()).hasSize(2);
        assertThat(result.containers().get(0).id()).isEqualTo("c1");
        assertThat(result.containers().get(1).id()).isEqualTo("c2");
        verify(dockerRestClient).listContainers();
    }
}