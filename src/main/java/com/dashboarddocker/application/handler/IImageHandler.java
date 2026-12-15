package com.dashboarddocker.application.handler;

import com.dashboarddocker.application.dto.response.ImagesResponseDto;
import com.dashboarddocker.application.dto.response.ImageResponseDto;

public interface IImageHandler {
    ImagesResponseDto listImages();
    ImageResponseDto getImage(String id);
}