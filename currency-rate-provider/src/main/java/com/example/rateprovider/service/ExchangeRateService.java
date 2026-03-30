package com.example.rateprovider.service;

import com.example.rateprovider.model.ExchangeRate;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;


public final class ExchangeRateService {

    private final String baseCurrency;
    private final String quoteCurrency;
    private final RateGenerationPolicy generationPolicy;
    private final Clock clock;

    public ExchangeRateService(String baseCurrency,
                               String quoteCurrency,
                               RateGenerationPolicy generationPolicy,
                               Clock clock) {
        this.baseCurrency = Objects.requireNonNull(baseCurrency, "baseCurrency");
        this.quoteCurrency = Objects.requireNonNull(quoteCurrency, "quoteCurrency");
        this.generationPolicy = Objects.requireNonNull(generationPolicy, "generationPolicy");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public ExchangeRate currentRate() {
        BigDecimal value = generationPolicy.generate();
        Instant now = clock.instant();
        return new ExchangeRate(baseCurrency, quoteCurrency, value, now);
    }
}
