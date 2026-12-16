package com.dashboarddocker.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VolumeTest {

    @Test
    void shouldCreateVolume() {
        Volume volume = new Volume(
                "test-volume",
                "local",
                "local",
                1
        );

        assertEquals("test-volume", volume.name());
        assertEquals("local", volume.driver());
        assertEquals("local", volume.scope());
        assertEquals(1, volume.containers());
    }

    @Test
    void shouldCreateVolumeWithZeroContainers() {
        Volume volume = new Volume(
                "test-volume",
                "local",
                "global",
                0
        );

        assertEquals(0, volume.containers());
    }
}