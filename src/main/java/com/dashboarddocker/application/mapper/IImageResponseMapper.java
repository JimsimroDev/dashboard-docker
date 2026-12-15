package com.dashboarddocker.application.mapper;

import com.dashboarddocker.application.dto.response.ImageResponseDto;
import com.dashboarddocker.domain.model.Image;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IImageResponseMapper {
    ImageResponseDto toDto(Image image);
    List<ImageResponseDto> toDtoList(List<Image> images);
}