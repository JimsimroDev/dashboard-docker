package com.dashboarddocker.domain.model;

import java.time.Instant;
import java.util.List;

public record Container(
    String id,
    String name,
    String image,
    String status,
    String ports,  // Changed from List<String> to String
    String networks,  // Changed from List<String> to String
    Instant createdAt
) {
}
