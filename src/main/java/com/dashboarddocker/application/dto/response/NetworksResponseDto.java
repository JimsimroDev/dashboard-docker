package com.dashboarddocker.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "List of networks")
public record NetworksResponseDto(
    @Schema(description = "List of networks") List<NetworkResponseDto> networks
) {
}