package com.dashboarddocker.application.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.dashboarddocker.application.dto.response.ContainerResponseDto;
import com.dashboarddocker.domain.model.Container;

@Mapper(componentModel = "spring")
public interface IContainerResponseMapper {
    ContainerResponseDto toDto(Container container);
    List<ContainerResponseDto> toDtoList(List<Container> containers);
}