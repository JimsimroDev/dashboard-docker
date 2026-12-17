package com.dashboarddocker.infrastructure.out.docker;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.dashboarddocker.domain.model.Container;
import com.dashboarddocker.domain.model.Image;
import com.dashboarddocker.domain.model.LogEntry;
import com.dashboarddocker.domain.model.Network;
import com.dashboarddocker.domain.model.Volume;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DockerRestClient {

    private static final String API_VERSION = "/v1.57";

    private final RestClient restClient;

    public DockerRestClient() {
        this(RestClient.builder(), "");
    }

    public DockerRestClient(RestClient.Builder restClientBuilder) {
        this(restClientBuilder, "");
    }

    public DockerRestClient(RestClient.Builder restClientBuilder, String dockerHost) {
        this.restClient = restClientBuilder
                .baseUrl("http://docker")
                .requestFactory(new DockerClientHttpRequestFactory(dockerHost))
                .build();
    }

    DockerRestClient(RestClient restClient) {
        this.restClient = restClient;
    }

    /** Check whether the Docker Engine API is responding. */
    public boolean isHealthy() {
        try {
            String response = restClient.method(HttpMethod.GET)
                    .uri("/_ping")
                    .retrieve()
                    .body(String.class);
            return response != null && "OK".equalsIgnoreCase(response.trim());
        } catch (Exception exception) {
            log.debug("Docker health check failed: {}", exception.getMessage());
            return false;
        }
    }

    /** Get all containers. */
    public List<Container> listContainers() {
        try {
            JsonNode response = get(API_VERSION + "/containers/json?all=1");
            if (response == null || !response.isArray()) {
                return Collections.emptyList();
            }
            List<Container> containers = new ArrayList<>();
            response.forEach(container -> containers.add(mapContainer(container, false)));
            return containers;
        } catch (Exception exception) {
            throw dockerFailure("listing containers", exception);
        }
    }

    /** Get container details by ID. */
    public Container getContainer(String id) {
        try {
            JsonNode response = restClient.method(HttpMethod.GET)
                    .uri(API_VERSION + "/containers/{id}/json", id)
                    .retrieve()
                    .body(JsonNode.class);
            return response == null ? null : mapContainer(response, true);
        } catch (Exception exception) {
            throw dockerFailure("getting container " + id, exception);
        }
    }

    /** Start a container. */
    public void startContainer(String id) {
        try {
            restClient.method(HttpMethod.POST)
                    .uri(API_VERSION + "/containers/{id}/start", id)
                    .retrieve()
                    .body(String.class);
        } catch (Exception exception) {
            throw dockerFailure("starting container " + id, exception);
        }
    }

    /** Stop a container. */
    public void stopContainer(String id) {
        try {
            restClient.method(HttpMethod.POST)
                    .uri(API_VERSION + "/containers/{id}/stop", id)
                    .retrieve()
                    .body(String.class);
        } catch (Exception exception) {
            throw dockerFailure("stop container " + id, exception);
        }
    }

    /** Unpause a container. */
    public void unpauseContainer(String id) {
        try {
            restClient.method(HttpMethod.POST)
                    .uri(API_VERSION + "/containers/{id}/unpause", id)
                    .retrieve()
                    .body(String.class);
        } catch (Exception exception) {
            throw dockerFailure("unpause container " + id, exception);
        }
    }

    /** Get recent container logs from Docker's multiplexed or TTY output. */
    public List<LogEntry> getContainerLogs(String id, int tail) {
        try {
            byte[] response = restClient.method(HttpMethod.GET)
                    .uri(API_VERSION + "/containers/{id}/logs?stdout=1&stderr=1&timestamps=1&tail={tail}", id, tail)
                    .retrieve()
                    .body(byte[].class);
            return parseLogs(response);
        } catch (Exception exception) {
            throw dockerFailure("getting logs for container " + id, exception);
        }
    }

    /** Get all networks. */
    public List<Network> listNetworks() {
        try {
            JsonNode response = get(API_VERSION + "/networks");
            if (response == null || !response.isArray()) {
                return Collections.emptyList();
            }
            List<Network> networks = new ArrayList<>();
            response.forEach(network -> networks.add(mapNetwork(network)));
            return networks;
        } catch (Exception exception) {
            throw dockerFailure("listing networks", exception);
        }
    }

    /** Get all images. */
    public List<Image> listImages() {
        try {
            JsonNode response = get(API_VERSION + "/images/json");
            if (response == null || !response.isArray()) {
                return Collections.emptyList();
            }
            List<Image> images = new ArrayList<>();
            response.forEach(image -> images.add(mapImage(image)));
            return images;
        } catch (Exception exception) {
            throw dockerFailure("listing images", exception);
        }
    }

    /** Get image details by ID. */
    public Image getImage(String id) {
        try {
            JsonNode response = restClient.method(HttpMethod.GET)
                    .uri(API_VERSION + "/images/{id}/json", id)
                    .retrieve()
                    .body(JsonNode.class);
            return response == null ? null : mapImage(response);
        } catch (Exception exception) {
            throw dockerFailure("getting image " + id, exception);
        }
    }

    /** Get all volumes. Docker returns volumes inside a response envelope. */
    public List<Volume> listVolumes() {
        try {
            JsonNode response = get(API_VERSION + "/volumes");
            JsonNode volumes = response == null ? null : response.get("Volumes");
            if (volumes == null || volumes.isNull()) {
                return Collections.emptyList();
            }
            if (!volumes.isArray()) {
                throw new IllegalStateException("Docker returned an invalid volumes response");
            }
            List<Volume> result = new ArrayList<>();
            volumes.forEach(volume -> result.add(new Volume(
                    text(volume, "Name"),
                    text(volume, "Driver"),
                    text(volume, "Scope"),
                    volume.path("UsageData").path("RefCount").asInt(0))));
            return result;
        } catch (Exception exception) {
            throw dockerFailure("listing volumes", exception);
        }
    }

    private static IllegalStateException dockerFailure(String operation, Exception cause) {
        log.error("Docker Engine request failed while {}: {}", operation, cause.getMessage(), cause);
        return new IllegalStateException("Docker Engine request failed while " + operation, cause);
    }

    private JsonNode get(String path) {
        return restClient.method(HttpMethod.GET)
                .uri(path)
                .retrieve()
                .body(JsonNode.class);
    }

    private static Container mapContainer(JsonNode node, boolean inspectResponse) {
        JsonNode config = node.path("Config");
        JsonNode networkSettings = node.path("NetworkSettings");
        JsonNode networksNode = networkSettings.path("Networks");
        String networks = fieldNames(networksNode).stream().collect(Collectors.joining(", "));
        String ports = inspectResponse
                ? formatInspectPorts(networkSettings.path("Ports"))
                : formatListPorts(node.path("Ports"));

        return new Container(
                text(node, "Id"),
                firstName(node.path("Names"), text(node, "Name")),
                inspectResponse ? text(config, "Image") : text(node, "Image"),
                inspectResponse ? text(node.path("State"), "Status") : text(node, "Status"),
                ports,
                networks,
                instant(node.get("Created")));
    }

    private static Network mapNetwork(JsonNode node) {
        List<String> containers = new ArrayList<>();
        JsonNode containerNodes = node.path("Containers");
        if (containerNodes.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = containerNodes.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                String name = text(entry.getValue(), "Name");
                containers.add(name == null ? entry.getKey() : name);
            }
        }
        return new Network(
                text(node, "Id"),
                text(node, "Name"),
                text(node, "Driver"),
                text(node, "Scope"),
                containers);
    }

    private static Image mapImage(JsonNode node) {
        String tagName = firstText(node.path("RepoTags"), "<none>:<none>");
        int colon = tagName.lastIndexOf(':');
        int slash = tagName.lastIndexOf('/');
        String name = colon > slash ? tagName.substring(0, colon) : tagName;
        String tag = colon > slash ? tagName.substring(colon + 1) : "<none>";
        JsonNode sizeNode = node.get("Size");
        Long size = sizeNode == null || sizeNode.isNull() ? null : sizeNode.asLong();
        return new Image(text(node, "Id"), name, tag, size, instant(node.get("Created")));
    }

    private static String formatListPorts(JsonNode ports) {
        if (!ports.isArray()) {
            return "";
        }
        List<String> values = new ArrayList<>();
        ports.forEach(port -> {
            String privatePort = text(port, "PrivatePort");
            String publicPort = text(port, "PublicPort");
            String type = text(port, "Type");
            String value = publicPort == null ? privatePort : publicPort + ":" + privatePort;
            values.add(type == null ? value : value + "/" + type);
        });
        return String.join(", ", values);
    }

    private static String formatInspectPorts(JsonNode ports) {
        if (!ports.isObject()) {
            return "";
        }
        List<String> values = new ArrayList<>();
        Iterator<Map.Entry<String, JsonNode>> fields = ports.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            JsonNode bindings = entry.getValue();
            if (!bindings.isArray() || bindings.isEmpty()) {
                values.add(entry.getKey());
                continue;
            }
            bindings.forEach(binding -> values.add(
                    text(binding, "HostPort") + ":" + entry.getKey()));
        }
        return String.join(", ", values);
    }

    private static List<String> fieldNames(JsonNode node) {
        if (node == null || !node.isObject()) {
            return Collections.emptyList();
        }
        List<String> names = new ArrayList<>();
        node.fieldNames().forEachRemaining(names::add);
        return names;
    }

    private static String firstName(JsonNode names, String fallback) {
        if (names != null && names.isArray() && !names.isEmpty()) {
            String name = names.get(0).asText();
            return name.startsWith("/") ? name.substring(1) : name;
        }
        return fallback != null && fallback.startsWith("/") ? fallback.substring(1) : fallback;
    }

    private static String firstText(JsonNode values, String fallback) {
        return values != null && values.isArray() && !values.isEmpty() ? values.get(0).asText() : fallback;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node == null ? null : node.get(field);
        return value == null || value.isNull() ? null : value.asText();
    }

    private static Instant instant(JsonNode value) {
        if (value == null || value.isNull()) {
            return null;
        }
        if (value.isNumber()) {
            return Instant.ofEpochSecond(value.asLong());
        }
        String text = value.asText();
        try {
            return Instant.parse(text);
        } catch (DateTimeParseException exception) {
            try {
                return Instant.ofEpochSecond(Long.parseLong(text));
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
    }

    private static List<LogEntry> parseLogs(byte[] response) {
        if (response == null || response.length == 0) {
            return Collections.emptyList();
        }
        String text = new String(extractLogPayload(response), StandardCharsets.UTF_8);
        List<LogEntry> entries = new ArrayList<>();
        for (String line : text.split("\\R")) {
            if (line.isEmpty()) {
                continue;
            }
            int separator = line.indexOf(' ');
            Instant timestamp = separator > 0 ? parseTimestamp(line.substring(0, separator)) : null;
            String message = timestamp == null ? line : line.substring(separator + 1);
            entries.add(new LogEntry(timestamp, message));
        }
        return entries;
    }

    private static byte[] extractLogPayload(byte[] response) {
        if (response.length < 8 || (response[0] != 1 && response[0] != 2)
                || response[1] != 0 || response[2] != 0 || response[3] != 0) {
            return response;
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int offset = 0;
        while (offset + 8 <= response.length
                && (response[offset] == 1 || response[offset] == 2)
                && response[offset + 1] == 0 && response[offset + 2] == 0 && response[offset + 3] == 0) {
            long length = ((long) (response[offset + 4] & 0xff) << 24)
                    | ((long) (response[offset + 5] & 0xff) << 16)
                    | ((long) (response[offset + 6] & 0xff) << 8)
                    | (response[offset + 7] & 0xffL);
            offset += 8;
            if (length > response.length - offset) {
                return response;
            }
            output.write(response, offset, (int) length);
            offset += (int) length;
        }
        return offset == response.length ? output.toByteArray() : response;
    }

    private static Instant parseTimestamp(String value) {
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }
}