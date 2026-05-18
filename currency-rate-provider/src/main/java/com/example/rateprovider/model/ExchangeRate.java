package com.example.rateprovider.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;


public final class ExchangeRate {
    private final String baseCurrency;
    private final String quoteCurrency;
    private final BigDecimal rate;
    private final Instant timestamp;

    public ExchangeRate(String baseCurrency, String quoteCurrency, BigDecimal rate, Instant timestamp) {
        this.baseCurrency = Objects.requireNonNull(baseCurrency, "baseCurrency");
        this.quoteCurrency = Objects.requireNonNull(quoteCurrency, "quoteCurrency");
        this.rate = Objects.requireNonNull(rate, "rate");
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
    }

    public String baseCurrency() {
        return baseCurrency;
    }

    public String quoteCurrency() {
        return quoteCurrency;
    }

    public BigDecimal rate() {
        return rate;
    }

    public Instant timestamp() {
        return timestamp;
    }
}
