package com.example.rateprovider.http;

import com.example.rateprovider.model.ExchangeRate;
import com.example.rateprovider.service.ExchangeRateService;
import com.example.rateprovider.util.JsonRateFormatter;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;


public final class RateHttpHandler implements HttpHandler {

    private final ExchangeRateService rateService;
    private final JsonRateFormatter formatter;

    public RateHttpHandler(ExchangeRateService rateService, JsonRateFormatter formatter) {
        this.rateService = Objects.requireNonNull(rateService, "rateService");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            respondWithMethodNotAllowed(exchange);
            return;
        }
        respondWithRate(exchange);
    }

    private void respondWithRate(HttpExchange exchange) throws IOException {
        ExchangeRate rate = rateService.currentRate();
        String responseBody = formatter.format(rate);
        byte[] bodyBytes = responseBody.getBytes(StandardCharsets.UTF_8);

        Headers headers = exchange.getResponseHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");

        exchange.sendResponseHeaders(200, bodyBytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bodyBytes);
        }
    }

    private void respondWithMethodNotAllowed(HttpExchange exchange) throws IOException {
        byte[] body = "Only GET is supported".getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(405, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }
}
