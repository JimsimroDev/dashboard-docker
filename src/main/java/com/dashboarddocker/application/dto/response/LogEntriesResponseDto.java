package com.dashboarddocker.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "List of log entries")
public record LogEntriesResponseDto(
    @Schema(description = "List of log entries") List<LogEntryResponseDto> entries
) {
}