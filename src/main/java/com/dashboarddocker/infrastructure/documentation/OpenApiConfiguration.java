package com.dashboarddocker.infrastructure.documentation;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(
    info = @Info(
        title = "Dashboard Docker API",
        version = "v1",
        description = "Docker Engine API wrapper for container, image, volume and network management"
    ),
    servers = @Server(url = "/")
)
public class OpenApiConfiguration {
}