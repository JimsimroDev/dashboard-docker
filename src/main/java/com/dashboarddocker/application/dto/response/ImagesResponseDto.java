package com.dashboarddocker.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "List of images")
public record ImagesResponseDto(
    @Schema(description = "List of images") List<ImageResponseDto> images
) {
}