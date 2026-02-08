package com.example.rateprinter;

import com.example.rateprinter.client.HttpRateClient;
import com.example.rateprinter.client.RateClient;
import com.example.rateprinter.service.RatePrinterService;
import com.example.rateprinter.util.RateParser;

import java.net.URI;
import java.time.Duration;
import java.util.Objects;


public final class RatePrinterApplication {

    private static final Duration DEFAULT_INTERVAL = Duration.ofSeconds(5);
    private static final String DEFAULT_ENDPOINT = "http://localhost:8080/api/rate";

    public static void main(String[] args) {
        URI endpoint = resolveEndpoint(args);
        Duration interval = resolveInterval(args);

        RateParser parser = new RateParser();
        RateClient client = new HttpRateClient(endpoint, parser);
        RatePrinterService printerService = new RatePrinterService(client, interval);

        addShutdownHook(printerService);
        printerService.start();
    }

    private static URI resolveEndpoint(String[] args) {
        if (Objects.nonNull(args) && args.length >= 1) {
            return URI.create(args[0]);
        }
        return URI.create(DEFAULT_ENDPOINT);
    }

    private static Duration resolveInterval(String[] args) {
        if (Objects.nonNull(args) && args.length >= 2) {
            try {
                long seconds = Long.parseLong(args[1]);
                return Duration.ofSeconds(Math.max(1, seconds));
            } catch (NumberFormatException ignored) {
                System.err.printf("Invalid interval '%s', using default %d seconds%n", args[1], DEFAULT_INTERVAL.getSeconds());
            }
        }
        return DEFAULT_INTERVAL;
    }

    private static void addShutdownHook(RatePrinterService printerService) {
        Runtime.getRuntime().addShutdownHook(new Thread(printerService::stop));
    }
}
