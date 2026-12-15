package com.dashboarddocker.application.handler;

import com.dashboarddocker.application.dto.response.VolumesResponseDto;

public interface IVolumeHandler {
    VolumesResponseDto listVolumes();
}