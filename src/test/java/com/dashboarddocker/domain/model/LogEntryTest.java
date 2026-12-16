package com.dashboarddocker.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class LogEntryTest {

    @Test
    void shouldCreateLogEntry() {
        Instant timestamp = Instant.now();
        LogEntry logEntry = new LogEntry(timestamp, "Test log message");

        assertEquals(timestamp, logEntry.timestamp());
        assertEquals("Test log message", logEntry.message());
    }

    @Test
    void shouldCreateLogEntryWithEmptyMessage() {
        LogEntry logEntry = new LogEntry(Instant.now(), "");

        assertEquals("", logEntry.message());
    }
}