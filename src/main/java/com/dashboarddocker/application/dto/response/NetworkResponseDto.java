package com.dashboarddocker.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Network response DTO")
public record NetworkResponseDto(
    @Schema(description = "Network ID") String id,
    @Schema(description = "Network name") String name,
    @Schema(description = "Network driver") String driver,
    @Schema(description = "Network scope") String scope,
    @Schema(description = "List of container IDs") List<String> containers
) {
}