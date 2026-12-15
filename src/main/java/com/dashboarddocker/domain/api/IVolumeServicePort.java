package com.dashboarddocker.domain.api;

import com.dashboarddocker.domain.model.Volume;

import java.util.List;

public interface IVolumeServicePort {
    List<Volume> listVolumes();
}