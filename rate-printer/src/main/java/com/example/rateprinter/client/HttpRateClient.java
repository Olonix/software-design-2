package com.example.rateprinter.client;

import com.example.rateprinter.client.dto.RateSnapshot;
import com.example.rateprinter.util.RateParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;


public final class HttpRateClient implements EndpointRateClient {

    private static final Logger log = LoggerFactory.getLogger(HttpRateClient.class);

    private final RateParser parser;
    private final String clientName;
    private final String clientHeaderName;
    private final int connectTimeoutMillis;
    private final int readTimeoutMillis;

    public HttpRateClient(RateParser parser) {
        this(parser, "rate-printer", "X-Client-Name", Duration.ofSeconds(2), Duration.ofSeconds(2));
    }

    public HttpRateClient(RateParser parser,
                          String clientName,
                          String clientHeaderName,
                          Duration connectTimeout,
                          Duration readTimeout) {
        this.parser = Objects.requireNonNull(parser, "parser");
        this.clientName = Objects.requireNonNull(clientName, "clientName");
        this.clientHeaderName = Objects.requireNonNull(clientHeaderName, "clientHeaderName");
        this.connectTimeoutMillis = toMillis(connectTimeout, "connectTimeout");
        this.readTimeoutMillis = toMillis(readTimeout, "readTimeout");
    }

    @Override
    public RateSnapshot fetch(URI endpoint) {
        Objects.requireNonNull(endpoint, "endpoint");
        logRequest(endpoint);
        try {
            return fetchSnapshot(endpoint);
        } catch (IOException exception) {
            log.warn("Failed to fetch rate from {}: {}", endpoint, exception.getMessage());
            return null;
        } catch (RuntimeException exception) {
            log.warn("Failed to parse rate from {}: {}", endpoint, exception.getMessage());
            return null;
        }
    }

    private RateSnapshot fetchSnapshot(URI endpoint) throws IOException {
        HttpURLConnection connection = openConnection(endpoint);
        try {
            int status = connection.getResponseCode();
            String responseBody = readBody(connection, status);
            logResponse(endpoint, status, responseBody);
            if (status != HttpURLConnection.HTTP_OK) {
                return null;
            }
            return parser.parse(responseBody);
        } finally {
            connection.disconnect();
        }
    }

    private HttpURLConnection openConnection(URI endpoint) throws IOException {
        URL url = endpoint.toURL();
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(connectTimeoutMillis);
        connection.setReadTimeout(readTimeoutMillis);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty(clientHeaderName, clientName);
        return connection;
    }

    private int toMillis(Duration duration, String fieldName) {
        Objects.requireNonNull(duration, fieldName);
        long millis = duration.toMillis();
        if (millis <= 0 || millis > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(fieldName + " must be between 1 ms and " + Integer.MAX_VALUE + " ms");
        }
        return (int) millis;
    }

    private String readBody(HttpURLConnection connection, int status) throws IOException {
        InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
        if (stream == null) {
            return "";
        }
        try (InputStream inputStream = stream) {
            return new String(readBytes(inputStream), StandardCharsets.UTF_8);
        }
    }

    private byte[] readBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, read);
        }
        return outputStream.toByteArray();
    }

    private void logRequest(URI endpoint) {
        log.info("Client request: endpoint={} client={}", endpoint, clientName);
    }

    private void logResponse(URI endpoint, int status, String responseBody) {
        log.info("Client response: endpoint={} status={} body={}", endpoint, status, responseBody);
    }
}
