package com.example.rateprovider.contract;

import com.example.rateprovider.http.HttpRateServer;
import com.example.rateprovider.http.RateHttpHandler;
import com.example.rateprovider.service.ExchangeRateService;
import com.example.rateprovider.service.RateGenerationPolicy;
import com.example.rateprovider.util.JsonRateFormatter;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Objects;


final class ProviderPactTestServer implements AutoCloseable {

    private final HttpRateServer server;

    private ProviderPactTestServer(HttpRateServer server) {
        this.server = Objects.requireNonNull(server, "server");
    }

    static ProviderPactTestServer start() throws IOException {
        HttpRateServer server = buildServer();
        server.start();
        return new ProviderPactTestServer(server);
    }

    @Override
    public void close() {
        server.stop();
    }

    private static HttpRateServer buildServer() throws IOException {
        return new HttpRateServer(
                RateProviderPactContract.PROVIDER_PORT,
                RateProviderPactContract.RATE_PATH,
                handler()
        );
    }

    private static RateHttpHandler handler() {
        return new RateHttpHandler(rateService(), new JsonRateFormatter());
    }

    private static ExchangeRateService rateService() {
        return new ExchangeRateService(
                "USD",
                "RUB",
                fixedRatePolicy(),
                fixedClock()
        );
    }

    private static RateGenerationPolicy fixedRatePolicy() {
        return () -> new BigDecimal("78.1234");
    }

    private static Clock fixedClock() {
        return Clock.fixed(Instant.parse("2026-03-10T08:00:00Z"), ZoneOffset.UTC);
    }
}
