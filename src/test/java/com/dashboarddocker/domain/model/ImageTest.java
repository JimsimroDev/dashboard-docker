package com.dashboarddocker.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ImageTest {

    @Test
    void shouldCreateImage() {
        Instant createdAt = Instant.now();
        Image image = new Image(
                "sha256:test",
                "nginx",
                "latest",
                1000000L,
                createdAt
        );

        assertEquals("sha256:test", image.id());
        assertEquals("nginx", image.name());
        assertEquals("latest", image.tag());
        assertEquals(1000000L, image.size());
        assertEquals(createdAt, image.createdAt());
    }

    @Test
    void shouldCreateImageWithZeroSize() {
        Image image = new Image(
                "sha256:test",
                "nginx",
                "latest",
                0L,
                Instant.now()
        );

        assertEquals(0L, image.size());
    }
}