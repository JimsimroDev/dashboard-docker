package com.dashboarddocker.application.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.dashboarddocker.application.dto.response.VolumeResponseDto;
import com.dashboarddocker.domain.model.Volume;

@Mapper(componentModel = "spring")
public interface IVolumeResponseMapper {
    VolumeResponseDto toDto(Volume volume);
    List<VolumeResponseDto> toDtoList(List<Volume> volumes);
}