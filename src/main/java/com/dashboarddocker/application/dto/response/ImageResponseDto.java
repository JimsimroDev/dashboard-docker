package com.dashboarddocker.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Image response DTO")
public record ImageResponseDto(
    @Schema(description = "Image ID") String id,
    @Schema(description = "Image name") String name,
    @Schema(description = "Image tag") String tag,
    @Schema(description = "Image size in bytes") Long size,
    @Schema(description = "Creation timestamp") Instant createdAt
) {
}