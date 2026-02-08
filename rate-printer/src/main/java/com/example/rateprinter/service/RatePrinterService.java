package com.example.rateprinter.service;

import com.example.rateprinter.client.RateClient;
import com.example.rateprinter.client.dto.RateSnapshot;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public final class RatePrinterService {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final RateClient rateClient;
    private final Duration interval;
    private final ScheduledExecutorService executor;

    public RatePrinterService(RateClient rateClient, Duration interval) {
        this.rateClient = Objects.requireNonNull(rateClient, "rateClient");
        this.interval = Objects.requireNonNull(interval, "interval");
        this.executor = Executors.newSingleThreadScheduledExecutor();
    }

    public void start() {
        executor.scheduleAtFixedRate(this::printRate, 0, interval.toSeconds(), TimeUnit.SECONDS);
    }

    public void stop() {
        executor.shutdownNow();
    }

    private void printRate() {
        RateSnapshot snapshot = rateClient.fetch();
        if (snapshot == null) {
            System.err.printf("[%s] Rate is unavailable%n", now());
            return;
        }
        System.out.printf("[%s] %s = %s (as of %s)%n",
                now(),
                snapshot.pair(),
                snapshot.rate(),
                snapshot.asOf());
    }

    private String now() {
        return LocalDateTime.now().format(TIME_FORMAT);
    }
}
