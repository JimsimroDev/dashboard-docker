package com.dashboarddocker.application.mapper;

import com.dashboarddocker.application.dto.response.VolumeResponseDto;
import com.dashboarddocker.domain.model.Volume;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IVolumeResponseMapper {
    VolumeResponseDto toDto(Volume volume);
    List<VolumeResponseDto> toDtoList(List<Volume> volumes);
}