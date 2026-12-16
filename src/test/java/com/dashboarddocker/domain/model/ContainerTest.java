package com.dashboarddocker.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ContainerTest {

    @Test
    void shouldCreateContainer() {
        Instant createdAt = Instant.now();
        Container container = new Container(
                "test-id",
                "test-container",
                "nginx:latest",
                "running",
                "8080:80",
                "bridge",
                createdAt
        );

        assertEquals("test-id", container.id());
        assertEquals("test-container", container.name());
        assertEquals("nginx:latest", container.image());
        assertEquals("running", container.status());
        assertEquals("8080:80", container.ports());
        assertEquals("bridge", container.networks());
        assertEquals(createdAt, container.createdAt());
    }

    @Test
    void shouldCreateContainerWithEmptyLists() {
        Container container = new Container(
                "test-id",
                "test-container",
                "nginx:latest",
                "exited",
                "",
                "",
                Instant.now()
        );

        assertEquals("", container.ports());
        assertEquals("", container.networks());
    }
}
