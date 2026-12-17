package com.dashboarddocker.application.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.dashboarddocker.application.dto.response.LogEntryResponseDto;
import com.dashboarddocker.domain.model.LogEntry;

@Mapper(componentModel = "spring")
public interface ILogEntryResponseMapper {
    LogEntryResponseDto toDto(LogEntry logEntry);
    List<LogEntryResponseDto> toDtoList(List<LogEntry> logEntries);
}