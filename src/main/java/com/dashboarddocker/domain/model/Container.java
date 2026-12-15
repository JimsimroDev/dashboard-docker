package com.dashboarddocker.domain.model;

import java.time.Instant;
import java.util.List;

public record Container(
    String id,
    String name,
    String image,
    String status,
    List<String> ports,
    List<String> networks,
    Instant createdAt
) {
}