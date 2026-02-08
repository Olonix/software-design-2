package com.example.rateprinter.client;

import com.example.rateprinter.client.dto.RateSnapshot;
import com.example.rateprinter.util.RateParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;


public final class HttpRateClient implements RateClient {

    private final URI endpoint;
    private final HttpClient httpClient;
    private final RateParser parser;

    public HttpRateClient(URI endpoint, RateParser parser) {
        this.endpoint = Objects.requireNonNull(endpoint, "endpoint");
        this.parser = Objects.requireNonNull(parser, "parser");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
    }

    @Override
    public RateSnapshot fetch() {
        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .GET()
                .header("Accept", "application/json")
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.err.printf("Unexpected status %d from %s%n", response.statusCode(), endpoint);
                return null;
            }
            return parser.parse(response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Rate fetch interrupted");
            return null;
        } catch (IOException e) {
            System.err.printf("Failed to fetch rate (IO): %s%n", e.getMessage());
            return null;
        } catch (RuntimeException e) {
            System.err.printf("Failed to fetch rate (parse error): %s%n", e.getMessage());
            return null;
        }
    }
}
