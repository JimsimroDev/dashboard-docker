package com.dashboarddocker.domain.spi;

import com.dashboarddocker.domain.model.Container;
import com.dashboarddocker.domain.model.LogEntry;
import com.dashboarddocker.domain.model.Image;

import java.util.List;

public interface IContainerPersistencePort {
    List<Container> listContainers();
    Container getContainer(String id);
    List<LogEntry> getContainerLogs(String id, int tail);
}