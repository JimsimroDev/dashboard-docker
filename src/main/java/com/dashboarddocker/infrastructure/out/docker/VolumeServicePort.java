package com.dashboarddocker.infrastructure.out.docker;

import java.util.List;

import com.dashboarddocker.domain.api.IVolumeServicePort;
import com.dashboarddocker.domain.model.Volume;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class VolumeServicePort implements IVolumeServicePort {

    private final DockerRestClient dockerRestClient;

    public VolumeServicePort(DockerRestClient dockerRestClient) {
        this.dockerRestClient = dockerRestClient;
    }

    @Override
    public List<Volume> listVolumes() {
        return dockerRestClient.listVolumes();
    }
}