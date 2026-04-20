package com.example.rateprinter.service;

import com.example.rateprinter.client.RateClient;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


class RatePrinterServiceTest {

    @Test
    void waitsForCurrentPrintCycleToFinishOnStop() throws Exception {
        CountDownLatch fetchStarted = new CountDownLatch(1);
        CountDownLatch allowFinish = new CountDownLatch(1);
        AtomicBoolean completed = new AtomicBoolean(false);

        RateClient rateClient = () -> {
            fetchStarted.countDown();
            waitForCompletion(allowFinish);
            completed.set(true);
            return null;
        };

        RatePrinterService service = new RatePrinterService(rateClient, Duration.ofDays(1), Duration.ofSeconds(1));
        service.start();
        assertTrue(fetchStarted.await(1, TimeUnit.SECONDS));

        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Future<?> stopFuture = executor.submit(service::stop);
            Thread.sleep(100);
            assertFalse(stopFuture.isDone());

            allowFinish.countDown();
            stopFuture.get(1, TimeUnit.SECONDS);
            assertTrue(completed.get());
        } finally {
            executor.shutdownNow();
        }
    }

    private void waitForCompletion(CountDownLatch allowFinish) {
        try {
            allowFinish.await(1, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for fetch completion", exception);
        }
    }
}
