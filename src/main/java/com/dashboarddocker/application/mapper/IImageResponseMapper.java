package com.dashboarddocker.application.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.dashboarddocker.application.dto.response.ImageResponseDto;
import com.dashboarddocker.domain.model.Image;

@Mapper(componentModel = "spring")
public interface IImageResponseMapper {
    ImageResponseDto toDto(Image image);
    List<ImageResponseDto> toDtoList(List<Image> images);
}