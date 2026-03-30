package com.example.rateprovider.api;

import com.example.rateprovider.model.ExchangeRate;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Objects;


public final class RateResponse {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_INSTANT;

    private final String pair;
    private final BigDecimal rate;
    private final String asOf;

    private RateResponse(String pair, BigDecimal rate, String asOf) {
        this.pair = Objects.requireNonNull(pair, "pair");
        this.rate = Objects.requireNonNull(rate, "rate");
        this.asOf = Objects.requireNonNull(asOf, "asOf");
    }

    public static RateResponse from(ExchangeRate exchangeRate) {
        String pair = exchangeRate.baseCurrency() + "/" + exchangeRate.quoteCurrency();
        String asOf = ISO_FORMATTER.format(exchangeRate.timestamp());
        return new RateResponse(pair, exchangeRate.rate(), asOf);
    }

    public String getPair() {
        return pair;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public String getAsOf() {
        return asOf;
    }
}
