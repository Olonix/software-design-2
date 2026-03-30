package com.example.rateprovider.service;

import com.example.rateprovider.metrics.ProviderMetrics;
import com.example.rateprovider.model.ExchangeRate;
import io.micrometer.core.instrument.Timer;

import java.util.Objects;


public final class ProviderRequestService {

    private final ExchangeRateService exchangeRateService;
    private final ProviderMetrics providerMetrics;

    public ProviderRequestService(ExchangeRateService exchangeRateService,
                                  ProviderMetrics providerMetrics) {
        this.exchangeRateService = Objects.requireNonNull(exchangeRateService, "exchangeRateService");
        this.providerMetrics = Objects.requireNonNull(providerMetrics, "providerMetrics");
    }

    public ExchangeRate loadRate(String clientName) {
        Timer.Sample sample = providerMetrics.startSample();
        providerMetrics.recordRequest(clientName);
        try {
            ExchangeRate exchangeRate = exchangeRateService.currentRate();
            providerMetrics.recordLatency(sample, clientName);
            return exchangeRate;
        } catch (RuntimeException exception) {
            providerMetrics.recordServerError(clientName);
            providerMetrics.recordLatency(sample, clientName);
            throw exception;
        }
    }
}
