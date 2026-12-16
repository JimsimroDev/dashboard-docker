package com.dashboarddocker.infrastructure.out.mapper;

import com.dashboarddocker.application.mapper.IContainerResponseMapper;
import com.dashboarddocker.application.dto.response.ContainerResponseDto;
import com.dashboarddocker.domain.model.Container;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.stream.Collectors;

public class ContainerResponseMapper implements IContainerResponseMapper {

    @Override
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "image", source = "image")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "ports", source = "ports")
    @Mapping(target = "networks", source = "networks")
    @Mapping(target = "createdAt", source = "createdAt")
    public ContainerResponseDto toDto(Container container) {
        return new ContainerResponseDto(
                container.id(),
                container.name(),
                container.image(),
                container.status(),
                container.ports(),
                container.networks(),
                container.createdAt()
        );
    }

    @Override
    public List<ContainerResponseDto> toDtoList(List<Container> containers) {
        return containers.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public static IContainerResponseMapper mapper() {
        return Mappers.getMapper(IContainerResponseMapper.class);
    }
}