package com.dashboarddocker.domain.model;

public record Volume(
    String name,
    String driver,
    String scope,
    int containers
) {
}