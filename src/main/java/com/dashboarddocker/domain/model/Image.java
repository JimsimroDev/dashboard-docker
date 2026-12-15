package com.dashboarddocker.domain.model;

import java.time.Instant;

public record Image(
    String id,
    String name,
    String tag,
    Long size,
    Instant createdAt
) {
}