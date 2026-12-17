package com.dashboarddocker.domain.spi;

import java.util.List;

import com.dashboarddocker.domain.model.Container;
import com.dashboarddocker.domain.model.LogEntry;

public interface IContainerPersistencePort {
    List<Container> listContainers();
    Container getContainer(String id);
    List<LogEntry> getContainerLogs(String id, int tail);
    
    void startContainer(String id);
    void stopContainer(String id);
    void unpauseContainer(String id);
}