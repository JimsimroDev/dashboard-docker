package com.dashboarddocker.application.handler.impl;

import com.dashboarddocker.application.dto.response.ImagesResponseDto;
import com.dashboarddocker.application.dto.response.ImageResponseDto;
import com.dashboarddocker.application.mapper.IImageResponseMapper;
import com.dashboarddocker.application.handler.IImageHandler;
import com.dashboarddocker.domain.api.IImageServicePort;
import org.springframework.stereotype.Service;

@Service
public class ImageHandler implements IImageHandler {

    private final IImageServicePort imageServicePort;
    private final IImageResponseMapper imageResponseMapper;

    public ImageHandler(IImageServicePort imageServicePort,
                        IImageResponseMapper imageResponseMapper) {
        this.imageServicePort = imageServicePort;
        this.imageResponseMapper = imageResponseMapper;
    }

    @Override
    public ImagesResponseDto listImages() {
        var images = imageServicePort.listImages();
        return new ImagesResponseDto(imageResponseMapper.toDtoList(images));
    }

    @Override
    public ImageResponseDto getImage(String id) {
        var image = imageServicePort.getImage(id);
        if (image == null) {
            throw new com.dashboarddocker.infrastructure.exceptionhandler.NoDataFoundException("Image not found: " + id);
        }
        return imageResponseMapper.toDto(image);
    }
}