package com.dashboarddocker.domain.spi;

import com.dashboarddocker.domain.model.Volume;

import java.util.List;

public interface IVolumePersistencePort {
    List<Volume> listVolumes();
}