package com.dashboarddocker.application.mapper;

import com.dashboarddocker.application.dto.response.NetworkResponseDto;
import com.dashboarddocker.domain.model.Network;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface INetworkResponseMapper {
    NetworkResponseDto toDto(Network network);
    List<NetworkResponseDto> toDtoList(List<Network> networks);
}