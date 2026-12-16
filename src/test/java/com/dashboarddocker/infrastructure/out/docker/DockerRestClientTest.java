package com.dashboarddocker.infrastructure.out.docker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.dashboarddocker.domain.model.Network;
import com.dashboarddocker.domain.model.Container;
import com.dashboarddocker.domain.model.Image;
import com.dashboarddocker.domain.model.LogEntry;
import com.dashboarddocker.domain.model.Volume;

class DockerRestClientTest {

    @Test
    void listVolumesUsesCorrectEndpointAndUnwrapsDockerResponse() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost/v1.57/volumes"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"Volumes":[{"Name":"data","Driver":"local","Scope":"local",
                          "UsageData":{"RefCount":2}}],"Warnings":[]}
                        """, MediaType.APPLICATION_JSON));

        DockerRestClient client = new DockerRestClient(builder.baseUrl("http://localhost").build());

        List<Volume> volumes = client.listVolumes();

        assertThat(volumes).containsExactly(new Volume("data", "local", "local", 2));
        server.verify();
    }

    @Test
    void listVolumesPropagatesDockerEngineErrorsInsteadOfReturningAnEmptyList() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost/v1.57/volumes"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        DockerRestClient client = new DockerRestClient(builder.baseUrl("http://localhost").build());

        assertThatThrownBy(client::listVolumes)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Docker Engine request failed while listing volumes");
        server.verify();
    }

    @Test
    void listNetworksUsesCorrectEndpointAndMapsDockerFields() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost/v1.57/networks"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [{"Id":"network-id","Name":"bridge","Driver":"bridge","Scope":"local",
                          "Containers":{"container-id":{"Name":"web"}}}]
                        """, MediaType.APPLICATION_JSON));

        DockerRestClient client = new DockerRestClient(builder.baseUrl("http://localhost").build());

        List<Network> networks = client.listNetworks();

        assertThat(networks).containsExactly(new Network(
                "network-id", "bridge", "bridge", "local", List.of("web")));
        server.verify();
    }

    @Test
    void listContainersMapsDockerNamesPortsNetworksAndCreationTime() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost/v1.57/containers/json?all=1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [{"Id":"container-id","Names":["/web"],"Image":"nginx:latest",
                          "Status":"Up 2 minutes","Created":1700000000,
                          "Ports":[{"PrivatePort":80,"PublicPort":8080,"Type":"tcp"}],
                          "NetworkSettings":{"Networks":{"bridge":{}}}}]
                        """, MediaType.APPLICATION_JSON));

        DockerRestClient client = new DockerRestClient(builder.baseUrl("http://localhost").build());

        assertThat(client.listContainers()).containsExactly(new Container(
                "container-id", "web", "nginx:latest", "Up 2 minutes", "8080:80/tcp", "bridge",
                Instant.ofEpochSecond(1_700_000_000L)));
        server.verify();
    }

    @Test
    void getContainerUsesInspectEndpointAndMapsNestedDockerFields() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost/v1.57/containers/c1/json"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"Id":"c1","Name":"/web","Created":"2024-01-01T00:00:00Z",
                          "Config":{"Image":"nginx:latest"},"State":{"Status":"running"},
                          "NetworkSettings":{"Networks":{"bridge":{}},
                            "Ports":{"80/tcp":[{"HostPort":"8080"}]}}}
                        """, MediaType.APPLICATION_JSON));

        DockerRestClient client = new DockerRestClient(builder.baseUrl("http://localhost").build());

        assertThat(client.getContainer("c1")).isEqualTo(new Container(
                "c1", "web", "nginx:latest", "running", "8080:80/tcp", "bridge",
                Instant.parse("2024-01-01T00:00:00Z")));
        server.verify();
    }

    @Test
    void listImagesMapsRepositoryTagAndCreationTime() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost/v1.57/images/json"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [{"Id":"image-id","RepoTags":["nginx:1.27"],"Size":1234,"Created":1700000000}]
                        """, MediaType.APPLICATION_JSON));

        DockerRestClient client = new DockerRestClient(builder.baseUrl("http://localhost").build());

        assertThat(client.listImages()).containsExactly(new Image(
                "image-id", "nginx", "1.27", 1234L, Instant.ofEpochSecond(1_700_000_000L)));
        server.verify();
    }

    @Test
    void getContainerLogsUnwrapsDockerMultiplexedResponse() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost/v1.57/containers/c1/logs?stdout=1&stderr=1&timestamps=1&tail=20"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(multiplexedLog("2024-01-01T00:00:00Z started\n"),
                        MediaType.APPLICATION_OCTET_STREAM));

        DockerRestClient client = new DockerRestClient(builder.baseUrl("http://localhost").build());

        assertThat(client.getContainerLogs("c1", 20)).containsExactly(
                new LogEntry(Instant.parse("2024-01-01T00:00:00Z"), "started"));
        server.verify();
    }

    @Test
    void configuredLoopbackDockerHostUsesTheRequestedSocketAndHttpPath() throws Exception {
        try (ServerSocket serverSocket = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"));
             ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Future<String> requestLine = executor.submit(() -> {
                try (Socket socket = serverSocket.accept();
                     BufferedReader reader = new BufferedReader(
                             new InputStreamReader(socket.getInputStream(), StandardCharsets.ISO_8859_1))) {
                    String line = reader.readLine();
                    String header;
                    while ((header = reader.readLine()) != null && !header.isEmpty()) {
                        // Consume request headers before sending the response.
                    }
                    byte[] body = "{\"Volumes\":[],\"Warnings\":[]}".getBytes(StandardCharsets.UTF_8);
                    socket.getOutputStream().write(("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\n"
                            + "Content-Length: " + body.length + "\r\nConnection: close\r\n\r\n")
                            .getBytes(StandardCharsets.ISO_8859_1));
                    socket.getOutputStream().write(body);
                    socket.getOutputStream().flush();
                    return line;
                }
            });

            DockerRestClient client = new DockerRestClient(
                    RestClient.builder(), "tcp://127.0.0.1:" + serverSocket.getLocalPort());

            assertThat(client.listVolumes()).isEmpty();
            assertThat(requestLine.get(5, TimeUnit.SECONDS)).isEqualTo("GET /v1.57/volumes HTTP/1.1");
        }
    }

    @Test
    void tcpDockerHostRejectsNonLoopbackAddresses() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new DockerClientHttpRequestFactory("tcp://192.0.2.1:2375"))
                .withMessageContaining("loopback");
    }

    @Test
    void startContainerPostsToStartEndpoint() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost/v1.57/containers/c1/start"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess());

        DockerRestClient client = new DockerRestClient(builder.baseUrl("http://localhost").build());

        client.startContainer("c1");
        server.verify();
    }

    private static byte[] multiplexedLog(String text) {
        byte[] payload = text.getBytes(StandardCharsets.UTF_8);
        byte[] frame = new byte[payload.length + 8];
        frame[0] = 1;
        frame[4] = (byte) (payload.length >>> 24);
        frame[5] = (byte) (payload.length >>> 16);
        frame[6] = (byte) (payload.length >>> 8);
        frame[7] = (byte) payload.length;
        System.arraycopy(payload, 0, frame, 8, payload.length);
        return frame;
    }
}