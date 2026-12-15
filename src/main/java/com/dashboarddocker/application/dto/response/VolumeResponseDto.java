package com.dashboarddocker.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Volume response DTO")
public record VolumeResponseDto(
    @Schema(description = "Volume name") String name,
    @Schema(description = "Volume driver") String driver,
    @Schema(description = "Volume scope") String scope,
    @Schema(description = "Number of containers using this volume") int containers
) {
}