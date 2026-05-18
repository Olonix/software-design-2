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
    private final Duration shutdownTimeout;
    private final ScheduledExecutorService executor;
    private boolean started;

    public RatePrinterService(RateClient rateClient, Duration interval, Duration shutdownTimeout) {
        this.rateClient = Objects.requireNonNull(rateClient, "rateClient");
        this.interval = Objects.requireNonNull(interval, "interval");
        this.shutdownTimeout = Objects.requireNonNull(shutdownTimeout, "shutdownTimeout");
        this.executor = Executors.newSingleThreadScheduledExecutor();
    }

    public synchronized void start() {
        if (started) {
            return;
        }
        executor.scheduleAtFixedRate(this::safePrintRate, 0, interval.toMillis(), TimeUnit.MILLISECONDS);
        started = true;
    }

    public synchronized void stop() {
        if (!started) {
            return;
        }
        started = false;
        executor.shutdown();
        awaitTermination();
    }

    private void awaitTermination() {
        try {
            if (!executor.awaitTermination(shutdownTimeout.toMillis(), TimeUnit.MILLISECONDS)) {
                log.warn("Rate printer did not stop within {}", shutdownTimeout);
                executor.shutdownNow();
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            log.warn("Rate printer shutdown interrupted");
            executor.shutdownNow();
        }
    }

    private void safePrintRate() {
        try {
            printRate();
        } catch (RuntimeException exception) {
            log.warn("Rate print cycle failed: {}", exception.getMessage());
        }
    }

    private void printRate() {
        RateSnapshot snapshot = rateClient.fetch();
        if (snapshot == null) {
            log.warn("[{}] Rate is unavailable", now());
            return;
        }
        log.info("[{}] {} = {} (as of {})", now(), snapshot.pair(), snapshot.rate(), snapshot.asOf());
    }

    private String now() {
        return LocalDateTime.now().format(TIME_FORMAT);
    }
}
