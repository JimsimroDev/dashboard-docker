package com.dashboarddocker.domain.model;

import java.time.Instant;

public record LogEntry(
    Instant timestamp,
    String message
) {
}