package com.dashboarddocker.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Log entry response DTO")
public record LogEntryResponseDto(
    @Schema(description = "Timestamp") Instant timestamp,
    @Schema(description = "Log message") String message
) {
}