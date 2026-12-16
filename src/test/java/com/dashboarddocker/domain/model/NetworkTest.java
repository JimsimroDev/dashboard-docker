package com.dashboarddocker.domain.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NetworkTest {

    @Test
    void shouldCreateNetwork() {
        Network network = new Network(
                "network-id",
                "test-network",
                "bridge",
                "local",
                List.of("container1", "container2")
        );

        assertEquals("network-id", network.id());
        assertEquals("test-network", network.name());
        assertEquals("bridge", network.driver());
        assertEquals("local", network.scope());
        assertEquals(2, network.containers().size());
    }

    @Test
    void shouldCreateNetworkWithEmptyContainers() {
        Network network = new Network(
                "network-id",
                "test-network",
                "overlay",
                "global",
                List.of()
        );

        assertEquals(0, network.containers().size());
    }
}