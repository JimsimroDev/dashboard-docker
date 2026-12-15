package com.dashboarddocker.application.mapper;

import com.dashboarddocker.application.dto.response.ContainerResponseDto;
import com.dashboarddocker.domain.model.Container;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IContainerResponseMapper {
    ContainerResponseDto toDto(Container container);
    List<ContainerResponseDto> toDtoList(List<Container> containers);
}