package com.example.rateprovider;

import com.example.rateprovider.http.HttpRateServer;
import com.example.rateprovider.http.RateHttpHandler;
import com.example.rateprovider.model.ExchangeRate;
import com.example.rateprovider.service.ExchangeRateService;
import com.example.rateprovider.service.RateGenerationPolicy;
import com.example.rateprovider.service.RandomRateGenerationPolicy;
import com.example.rateprovider.util.JsonRateFormatter;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.Objects;


public final class CurrencyRateProviderApplication {

    private static final int DEFAULT_PORT = 8080;
    private static final String DEFAULT_PATH = "/api/rate";

    public static void main(String[] args) throws IOException {
        int port = resolvePort(args);

        RateGenerationPolicy generationPolicy = new RandomRateGenerationPolicy(
                new BigDecimal("77.50"),
                new BigDecimal("3.75")
        );
        ExchangeRateService rateService = new ExchangeRateService(
                "USD",
                "RUB",
                generationPolicy,
                Clock.systemUTC()
        );

        JsonRateFormatter formatter = new JsonRateFormatter();
        RateHttpHandler handler = new RateHttpHandler(rateService, formatter);

        HttpRateServer server = new HttpRateServer(port, DEFAULT_PATH, handler);
        addShutdownHook(server);

        server.start();
        System.out.printf("Currency rate provider started on port %d, path %s%n", port, DEFAULT_PATH);
    }

    private static int resolvePort(String[] args) {
        if (Objects.isNull(args) || args.length == 0) {
            return DEFAULT_PORT;
        }
        try {
            return Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.err.printf("Invalid port '%s', using default %d%n", args[0], DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }

    private static void addShutdownHook(HttpRateServer server) {
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
    }
}
