package com.example.rateprovider.util;

import com.example.rateprovider.model.ExchangeRate;

import java.time.format.DateTimeFormatter;
import java.util.Objects;


public final class JsonRateFormatter {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_INSTANT;

    public String format(ExchangeRate rate) {
        Objects.requireNonNull(rate, "rate");
        StringBuilder builder = new StringBuilder();
        builder.append('{')
                .append("\"pair\":\"")
                .append(rate.baseCurrency())
                .append('/')
                .append(rate.quoteCurrency())
                .append("\",")
                .append("\"rate\":")
                .append(rate.rate())
                .append(',')
                .append("\"asOf\":\"")
                .append(ISO_FORMATTER.format(rate.timestamp()))
                .append("\"")
                .append('}');
        return builder.toString();
    }
}
