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
    @Schema(description = "Port mappings") String ports,  // Changed from List<String> to String
    @Schema(description = "Connected networks") String networks,  // Changed from List<String> to String
    @Schema(description = "Creation timestamp") Instant createdAt
) {
}
