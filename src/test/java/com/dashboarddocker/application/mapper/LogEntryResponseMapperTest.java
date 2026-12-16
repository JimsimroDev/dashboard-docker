package com.dashboarddocker.application.mapper;

import com.dashboarddocker.application.dto.response.LogEntryResponseDto;
import com.dashboarddocker.domain.model.LogEntry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LogEntryResponseMapperTest {

    @Autowired
    private ILogEntryResponseMapper mapper;

    @Test
    void shouldMapLogEntryToDto() {
        LogEntry logEntry = new LogEntry(Instant.now(), "Test log message");

        LogEntryResponseDto dto = mapper.toDto(logEntry);

        assertNotNull(dto.timestamp());
        assertEquals("Test log message", dto.message());
    }

    @Test
    void shouldMapLogEntryListToDtoList() {
        LogEntry log1 = new LogEntry(Instant.now(), "Log 1");
        LogEntry log2 = new LogEntry(Instant.now(), "Log 2");

        List<LogEntryResponseDto> dtos = mapper.toDtoList(List.of(log1, log2));

        assertEquals(2, dtos.size());
        assertEquals("Log 1", dtos.get(0).message());
        assertEquals("Log 2", dtos.get(1).message());
    }
}