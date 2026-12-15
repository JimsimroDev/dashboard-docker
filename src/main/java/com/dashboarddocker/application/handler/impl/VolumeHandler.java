package com.dashboarddocker.application.handler.impl;

import com.dashboarddocker.application.dto.response.VolumesResponseDto;
import com.dashboarddocker.application.mapper.IVolumeResponseMapper;
import com.dashboarddocker.application.handler.IVolumeHandler;
import com.dashboarddocker.domain.api.IVolumeServicePort;
import org.springframework.stereotype.Service;

@Service
public class VolumeHandler implements IVolumeHandler {

    private final IVolumeServicePort volumeServicePort;
    private final IVolumeResponseMapper volumeResponseMapper;

    public VolumeHandler(IVolumeServicePort volumeServicePort,
                         IVolumeResponseMapper volumeResponseMapper) {
        this.volumeServicePort = volumeServicePort;
        this.volumeResponseMapper = volumeResponseMapper;
    }

    @Override
    public VolumesResponseDto listVolumes() {
        var volumes = volumeServicePort.listVolumes();
        return new VolumesResponseDto(volumeResponseMapper.toDtoList(volumes));
    }
}