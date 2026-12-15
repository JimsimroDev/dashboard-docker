package com.dashboarddocker.domain.api;

import com.dashboarddocker.domain.model.Container;
import com.dashboarddocker.domain.model.LogEntry;
import com.dashboarddocker.domain.model.Image;

import java.util.List;

public interface IContainerServicePort {
    List<Container> listContainers();
    Container getContainer(String id);
    List<LogEntry> getContainerLogs(String id, int tail);
}