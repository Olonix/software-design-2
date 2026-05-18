package com.example.rateprovider.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.Timer;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;


public final class ProviderMetrics {

    private final MeterRegistry meterRegistry;

    public ProviderMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public Timer.Sample startSample() {
        return Timer.start(meterRegistry);
    }

    public void recordRequest(String clientName) {
        requestCounter(clientName).increment();
    }

    public void recordServerError(String clientName) {
        errorCounter(clientName).increment();
    }

    public void recordLatency(Timer.Sample sample, String clientName) {
        sample.stop(requestTimer(clientName));
    }

    private Counter requestCounter(String clientName) {
        return Counter.builder("rate_provider_requests")
                .description("Total provider requests grouped by client")
                .tags(clientTags(clientName))
                .register(meterRegistry);
    }

    private Counter errorCounter(String clientName) {
        return Counter.builder("rate_provider_server_errors")
                .description("Total provider 5xx errors grouped by client")
                .tags(clientTags(clientName))
                .register(meterRegistry);
    }

    private Timer requestTimer(String clientName) {
        return Timer.builder("rate_provider_request_latency")
                .description("Provider request latency")
                .publishPercentileHistogram()
                .serviceLevelObjectives(
                        Duration.ofMillis(50),
                        Duration.ofMillis(100),
                        Duration.ofMillis(250),
                        Duration.ofMillis(500),
                        Duration.ofSeconds(1)
                )
                .tags(clientTags(clientName))
                .register(meterRegistry);
    }

    private Iterable<Tag> clientTags(String clientName) {
        List<Tag> tags = Arrays.asList(Tag.of("client", clientName));
        return tags;
    }
}
