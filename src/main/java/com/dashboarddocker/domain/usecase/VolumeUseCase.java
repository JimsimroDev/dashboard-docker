package com.dashboarddocker.domain.usecase;

import com.dashboarddocker.domain.api.IVolumeServicePort;
import com.dashboarddocker.domain.model.Volume;
import com.dashboarddocker.domain.spi.IVolumePersistencePort;

import java.util.List;

public class VolumeUseCase implements IVolumeServicePort {

    private final IVolumePersistencePort volumePersistencePort;

    public VolumeUseCase(IVolumePersistencePort volumePersistencePort) {
        this.volumePersistencePort = volumePersistencePort;
    }

    @Override
    public List<Volume> listVolumes() {
        return volumePersistencePort.listVolumes();
    }
}