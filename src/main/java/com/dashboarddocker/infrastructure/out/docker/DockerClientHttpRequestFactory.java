package com.dashboarddocker.infrastructure.out.docker;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.BufferedInputStream;
import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.net.UnixDomainSocketAddress;
import java.nio.channels.Channels;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpResponse;

/** HTTP transport for Docker's local Unix socket, Windows named pipe, or loopback TCP endpoint. */
public final class DockerClientHttpRequestFactory implements ClientHttpRequestFactory {

    private static final int CONNECT_TIMEOUT_MILLIS = 5_000;
    private static final int READ_TIMEOUT_MILLIS = 30_000;
    private static final int MAX_HEADER_BYTES = 64 * 1024;

    private final DockerEndpoint endpoint;
    private final NamedPipeRequestGuard namedPipeRequestGuard = new NamedPipeRequestGuard();

    public DockerClientHttpRequestFactory(String dockerHost) {
        this.endpoint = DockerEndpoint.parse(dockerHost);
    }

    @Override
    public ClientHttpRequest createRequest(URI uri, HttpMethod httpMethod) {
        return new DockerClientHttpRequest(uri, httpMethod, endpoint, namedPipeRequestGuard);
    }

    private static final class DockerClientHttpRequest implements ClientHttpRequest {

        private final URI uri;
        private final HttpMethod method;
        private final DockerEndpoint endpoint;
        private final NamedPipeRequestGuard namedPipeRequestGuard;
        private final HttpHeaders headers = new HttpHeaders();
        private final Map<String, Object> attributes = new HashMap<>();
        private final ByteArrayOutputStream body = new ByteArrayOutputStream();

        private DockerClientHttpRequest(URI uri, HttpMethod method, DockerEndpoint endpoint,
                                        NamedPipeRequestGuard namedPipeRequestGuard) {
            this.uri = uri;
            this.method = method;
            this.endpoint = endpoint;
            this.namedPipeRequestGuard = namedPipeRequestGuard;
        }

        @Override
        public HttpMethod getMethod() {
            return method;
        }

        @Override
        public URI getURI() {
            return uri;
        }

        @Override
        public Map<String, Object> getAttributes() {
            return attributes;
        }

        @Override
        public HttpHeaders getHeaders() {
            return headers;
        }

        @Override
        public OutputStream getBody() {
            return body;
        }

        @Override
        public ClientHttpResponse execute() throws IOException {
            byte[] requestBody = body.toByteArray();
            headers.setContentLength(requestBody.length);
            headers.set("Host", endpoint.hostHeader());
            headers.set("Connection", "close");

            if (endpoint.isNamedPipe()) {
                return namedPipeRequestGuard.execute(() -> executeWithConnection(requestBody));
            }
            return executeWithConnection(requestBody);
        }

        private ClientHttpResponse executeWithConnection(byte[] requestBody) throws IOException {
            try (Connection connection = endpoint.open()) {
                writeRequest(connection.output(), requestBody);
                connection.output().flush();
                return readResponse(connection.input(), method);
            }
        }

        private void writeRequest(OutputStream output, byte[] requestBody) throws IOException {
            String path = uri.getRawPath();
            if (path == null || path.isBlank()) {
                path = "/";
            }
            if (uri.getRawQuery() != null) {
                path += "?" + uri.getRawQuery();
            }

            writeAscii(output, method.name() + " " + path + " HTTP/1.1\r\n");
            for (String name : headers.keySet()) {
                for (String value : headers.get(name)) {
                    writeAscii(output, name + ": " + value + "\r\n");
                }
            }
            writeAscii(output, "\r\n");
            output.write(requestBody);
        }
    }

    private static ClientHttpResponse readResponse(InputStream input, HttpMethod method) throws IOException {
        BufferedInputStream bufferedInput = new BufferedInputStream(input);
        String statusLine = readLine(bufferedInput);
        if (statusLine == null || statusLine.isBlank()) {
            throw new EOFException("Docker Engine closed the connection before returning an HTTP status");
        }

        String[] statusParts = statusLine.split(" ", 3);
        if (statusParts.length < 2) {
            throw new IOException("Invalid HTTP status from Docker Engine: " + statusLine);
        }

        int statusCode;
        try {
            statusCode = Integer.parseInt(statusParts[1]);
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid HTTP status from Docker Engine: " + statusLine, exception);
        }

        HttpHeaders responseHeaders = new HttpHeaders();
        int headerBytes = statusLine.length();
        String line;
        while ((line = readLine(bufferedInput)) != null && !line.isEmpty()) {
            headerBytes += line.length();
            if (headerBytes > MAX_HEADER_BYTES) {
                throw new IOException("Docker Engine response headers exceed the allowed size");
            }
            int separator = line.indexOf(':');
            if (separator <= 0) {
                throw new IOException("Invalid HTTP header from Docker Engine: " + line);
            }
            responseHeaders.add(line.substring(0, separator).trim(), line.substring(separator + 1).trim());
        }

        byte[] responseBody = readBody(bufferedInput, responseHeaders, statusCode, method);
        String statusText = statusParts.length == 3 ? statusParts[2] : "";
        return new DockerClientHttpResponse(statusCode, statusText, responseHeaders, responseBody);
    }

    private static byte[] readBody(InputStream input, HttpHeaders headers, int statusCode, HttpMethod method)
            throws IOException {
        if (method == HttpMethod.HEAD || statusCode == 204 || statusCode == 304
                || statusCode >= 100 && statusCode < 200) {
            return new byte[0];
        }

        String transferEncoding = headers.getFirst(HttpHeaders.TRANSFER_ENCODING);
        if (transferEncoding != null && transferEncoding.toLowerCase(Locale.ROOT).contains("chunked")) {
            return readChunkedBody(input);
        }

        long contentLength = headers.getContentLength();
        if (contentLength >= 0) {
            if (contentLength > Integer.MAX_VALUE) {
                throw new IOException("Docker Engine response is too large");
            }
            byte[] body = input.readNBytes((int) contentLength);
            if (body.length != contentLength) {
                throw new EOFException("Docker Engine closed the response before the body was complete");
            }
            return body;
        }
        return input.readAllBytes();
    }

    private static byte[] readChunkedBody(InputStream input) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        while (true) {
            String line = readLine(input);
            if (line == null) {
                throw new EOFException("Docker Engine closed a chunked response unexpectedly");
            }
            int extension = line.indexOf(';');
            String sizeValue = extension >= 0 ? line.substring(0, extension) : line;
            long chunkSize;
            try {
                chunkSize = Long.parseLong(sizeValue.trim(), 16);
            } catch (NumberFormatException exception) {
                throw new IOException("Invalid chunk size in Docker Engine response", exception);
            }

            if (chunkSize == 0) {
                while ((line = readLine(input)) != null && !line.isEmpty()) {
                    // Ignore optional trailer headers.
                }
                return body.toByteArray();
            }
            if (chunkSize > Integer.MAX_VALUE) {
                throw new IOException("Docker Engine response chunk is too large");
            }
            byte[] chunk = input.readNBytes((int) chunkSize);
            if (chunk.length != chunkSize) {
                throw new EOFException("Docker Engine closed a response chunk unexpectedly");
            }
            body.write(chunk);
            if (!"".equals(readLine(input))) {
                throw new IOException("Invalid chunk delimiter in Docker Engine response");
            }
        }
    }

    private static String readLine(InputStream input) throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        int value;
        while ((value = input.read()) != -1) {
            if (value == '\n') {
                byte[] bytes = line.toByteArray();
                int length = bytes.length > 0 && bytes[bytes.length - 1] == '\r' ? bytes.length - 1 : bytes.length;
                return new String(bytes, 0, length, StandardCharsets.ISO_8859_1);
            }
            line.write(value);
            if (line.size() > MAX_HEADER_BYTES) {
                throw new IOException("Docker Engine response line exceeds the allowed size");
            }
        }
        return line.size() == 0 ? null : line.toString(StandardCharsets.ISO_8859_1);
    }

    private static void writeAscii(OutputStream output, String value) throws IOException {
        output.write(value.getBytes(StandardCharsets.ISO_8859_1));
    }

    private static final class DockerClientHttpResponse implements ClientHttpResponse {

        private final HttpStatusCode statusCode;
        private final String statusText;
        private final HttpHeaders headers;
        private final byte[] body;

        private DockerClientHttpResponse(int statusCode, String statusText, HttpHeaders headers, byte[] body) {
            this.statusCode = HttpStatusCode.valueOf(statusCode);
            this.statusText = statusText;
            this.headers = headers;
            this.body = body;
        }

        @Override
        public HttpStatusCode getStatusCode() {
            return statusCode;
        }

        @Override
        public String getStatusText() {
            return statusText;
        }

        @Override
        public HttpHeaders getHeaders() {
            return headers;
        }

        @Override
        public InputStream getBody() {
            return new ByteArrayInputStream(body);
        }

        @Override
        public void close() {
            // The socket or pipe is closed after the response has been read.
        }
    }

    private interface Connection extends Closeable {
        InputStream input();

        OutputStream output();
    }

    private record StreamConnection(InputStream input, OutputStream output, Closeable closeable)
            implements Connection {
        @Override
        public void close() throws IOException {
            closeable.close();
        }
    }

    private record DockerEndpoint(Transport transport, String address, String host, int port) {

        private static DockerEndpoint parse(String configuredHost) {
            String value = configuredHost == null || configuredHost.isBlank()
                    ? defaultHost()
                    : configuredHost.trim();

            if (value.regionMatches(true, 0, "npipe:", 0, 6)) {
                return new DockerEndpoint(Transport.NAMED_PIPE, normalizePipePath(value), null, -1);
            }

            URI uri;
            try {
                uri = URI.create(value);
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException("Invalid Docker host: " + value, exception);
            }

            if ("unix".equalsIgnoreCase(uri.getScheme())) {
                if (uri.getPath() == null || uri.getPath().isBlank()) {
                    throw new IllegalArgumentException("Docker Unix socket path is missing: " + value);
                }
                return new DockerEndpoint(Transport.UNIX_SOCKET, uri.getPath(), null, -1);
            }

            if ("tcp".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme())) {
                String host = uri.getHost();
                if (host == null || host.isBlank()) {
                    throw new IllegalArgumentException("Docker host name is missing: " + value);
                }
                try {
                    if (!"localhost".equalsIgnoreCase(host) && !InetAddress.getByName(host).isLoopbackAddress()) {
                        throw new IllegalArgumentException("Docker TCP endpoints must use localhost or a loopback address");
                    }
                } catch (IOException exception) {
                    throw new IllegalArgumentException("Cannot resolve local Docker host: " + host, exception);
                }
                int port = uri.getPort();
                if (port < 0) {
                    port = "tcp".equalsIgnoreCase(uri.getScheme()) ? 2375 : 80;
                }
                return new DockerEndpoint(Transport.TCP, null, host, port);
            }

            throw new IllegalArgumentException(
                    "Unsupported Docker host scheme. Use npipe://, unix://, tcp://localhost, or http://localhost");
        }

        private static String defaultHost() {
            return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")
                    ? "npipe:////./pipe/docker_engine"
                    : "unix:///var/run/docker.sock";
        }

        private static String normalizePipePath(String value) {
            String pipeName = value.substring(value.indexOf(':') + 1).replace('/', '\\');
            while (pipeName.startsWith("\\")) {
                pipeName = pipeName.substring(1);
            }
            if (pipeName.startsWith(".\\")) {
                pipeName = pipeName.substring(2);
            }
            if (pipeName.regionMatches(true, 0, "pipe\\", 0, 5)) {
                pipeName = pipeName.substring(5);
            }
            if (pipeName.isBlank() || pipeName.contains("..")) {
                throw new IllegalArgumentException("Invalid Docker named pipe: " + value);
            }
            return "\\\\.\\pipe\\" + pipeName;
        }

        private String hostHeader() {
            return transport == Transport.TCP ? host + ":" + port : "docker";
        }

        private boolean isNamedPipe() {
            return transport == Transport.NAMED_PIPE;
        }

        private Connection open() throws IOException {
            return switch (transport) {
                case TCP -> openTcp();
                case UNIX_SOCKET -> openUnixSocket();
                case NAMED_PIPE -> openNamedPipe();
            };
        }

        private Connection openTcp() throws IOException {
            Socket socket = new Socket();
            socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MILLIS);
            socket.setSoTimeout(READ_TIMEOUT_MILLIS);
            return new StreamConnection(socket.getInputStream(), socket.getOutputStream(), socket);
        }

        private Connection openUnixSocket() throws IOException {
            SocketChannel channel = SocketChannel.open(java.net.StandardProtocolFamily.UNIX);
            channel.configureBlocking(true);
            channel.connect(UnixDomainSocketAddress.of(Path.of(address)));
            return new StreamConnection(Channels.newInputStream(channel), Channels.newOutputStream(channel), channel);
        }

        private Connection openNamedPipe() throws IOException {
            RandomAccessFile pipe = new RandomAccessFile(address, "rw");
            InputStream input = new InputStream() {
                @Override
                public int read() throws IOException {
                    return pipe.read();
                }

                @Override
                public int read(byte[] bytes, int offset, int length) throws IOException {
                    return pipe.read(bytes, offset, length);
                }
            };
            OutputStream output = new OutputStream() {
                @Override
                public void write(int value) throws IOException {
                    pipe.write(value);
                }

                @Override
                public void write(byte[] bytes, int offset, int length) throws IOException {
                    pipe.write(bytes, offset, length);
                }
            };
            return new StreamConnection(input, output, pipe);
        }
    }

    private enum Transport {
        TCP,
        UNIX_SOCKET,
        NAMED_PIPE
    }
}