package com.example.rateprinter.util;

import com.example.rateprinter.client.dto.RateSnapshot;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public final class RateParser {

    private static final Pattern RATE_PATTERN = Pattern.compile("\"rate\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?)");
    private static final Pattern PAIR_PATTERN = Pattern.compile("\"pair\"\\s*:\\s*\"([A-Z]{3}\\/[A-Z]{3})\"");
    private static final Pattern AS_OF_PATTERN = Pattern.compile("\"asOf\"\\s*:\\s*\"([^\"]+)\"");

    public RateSnapshot parse(String json) {
        Objects.requireNonNull(json, "json");
        String pair = extract(PAIR_PATTERN, json, "pair");
        BigDecimal rate = new BigDecimal(extract(RATE_PATTERN, json, "rate"));
        String asOf = extract(AS_OF_PATTERN, json, "asOf");
        return new RateSnapshot(pair, rate, asOf);
    }

    private String extract(Pattern pattern, String json, String fieldName) {
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalArgumentException("Missing field " + fieldName + " in response: " + json);
    }
}
