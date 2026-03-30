package com.example.rateprinter.client.dto;

import java.math.BigDecimal;
import java.util.Objects;


public final class RateSnapshot {
    private final String pair;
    private final BigDecimal rate;
    private final String asOf;

    public RateSnapshot(String pair, BigDecimal rate, String asOf) {
        this.pair = Objects.requireNonNull(pair, "pair");
        this.rate = Objects.requireNonNull(rate, "rate");
        this.asOf = Objects.requireNonNull(asOf, "asOf");
    }

    public String pair() {
        return pair;
    }

    public BigDecimal rate() {
        return rate;
    }

    public String asOf() {
        return asOf;
    }
}
