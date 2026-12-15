package com.dashboarddocker.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "List of volumes")
public record VolumesResponseDto(
    @Schema(description = "List of volumes") List<VolumeResponseDto> volumes
) {
}