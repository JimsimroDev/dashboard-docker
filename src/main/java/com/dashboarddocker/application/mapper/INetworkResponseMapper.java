package com.dashboarddocker.application.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.dashboarddocker.application.dto.response.NetworkResponseDto;
import com.dashboarddocker.domain.model.Network;

@Mapper(componentModel = "spring")
public interface INetworkResponseMapper {
    NetworkResponseDto toDto(Network network);
    List<NetworkResponseDto> toDtoList(List<Network> networks);
}