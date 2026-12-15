package com.dashboarddocker.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Container response DTO")
public record ContainerResponseDto(
    @Schema(description = "Container ID") String id,
    @Schema(description = "Container name") String name,
    @Schema(description = "Image name") String image,
    @Schema(description = "Container status") String status,
    @Schema(description = "Port mappings") List<String> ports,
    @Schema(description = "Connected networks") List<String> networks,
    @Schema(description = "Creation timestamp") Instant createdAt
) {
}