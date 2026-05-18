package com.example.rateprinter.service;

import com.example.rateprinter.client.RateClient;
import com.example.rateprinter.client.dto.RateSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public final class RatePrinterService {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Logger log = LoggerFactory.getLogger(RatePrinterService.class);

    private final RateClient rateClient;
    private final Duration interval;
    private final ScheduledExecutorService executor;
    private boolean started;

    public RatePrinterService(RateClient rateClient, Duration interval) {
        this.rateClient = Objects.requireNonNull(rateClient, "rateClient");
        this.interval = Objects.requireNonNull(interval, "interval");
        this.executor = Executors.newSingleThreadScheduledExecutor();
    }

    public synchronized void start() {
        if (started) {
            return;
        }
        executor.scheduleAtFixedRate(this::printRate, 0, interval.toSeconds(), TimeUnit.SECONDS);
        started = true;
    }

    public synchronized void stop() {
        executor.shutdownNow();
    }

    private void printRate() {
        RateSnapshot snapshot = rateClient.fetch();
        if (snapshot == null) {
            log.warn("[{}] Rate is unavailable", now());
            return;
        }
        log.info("[{}] {} = {} (as of {})",
                now(),
                snapshot.pair(),
                snapshot.rate(),
                snapshot.asOf());
    }

    private String now() {
        return LocalDateTime.now().format(TIME_FORMAT);
    }
}
