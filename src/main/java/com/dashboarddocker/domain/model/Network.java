package com.dashboarddocker.domain.model;

import java.util.List;

public record Network(
    String id,
    String name,
    String driver,
    String scope,
    List<String> containers
) {
}