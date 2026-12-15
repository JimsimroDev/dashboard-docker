package com.dashboarddocker.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "List of containers")
public record ContainersResponseDto(
    @Schema(description = "List of containers") List<ContainerResponseDto> containers
) {
}