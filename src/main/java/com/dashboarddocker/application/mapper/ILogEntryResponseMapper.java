package com.dashboarddocker.application.mapper;

import com.dashboarddocker.application.dto.response.LogEntryResponseDto;
import com.dashboarddocker.domain.model.LogEntry;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ILogEntryResponseMapper {
    LogEntryResponseDto toDto(LogEntry logEntry);
    List<LogEntryResponseDto> toDtoList(List<LogEntry> logEntries);
}