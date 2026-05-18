package com.example.rateprinter.contract;

import au.com.dius.pact.consumer.dsl.PactDslJsonBody;

import java.math.BigDecimal;


final class RateProviderPactContract {

    static final String CONSUMER_NAME = "rate-printer";
    static final String PROVIDER_NAME = "currency-rate-provider";
    static final String RATE_PATH = "/api/rate";
    static final String RATE_AVAILABLE_STATE = "rate is available";

    static final String EXAMPLE_PAIR = "USD/RUB";
    static final String EXAMPLE_AS_OF = "2026-03-10T08:00:00Z";

    private static final double EXAMPLE_RATE = 78.1234d;
    private static final String PAIR_REGEX = "[A-Z]{3}/[A-Z]{3}";
    private static final String AS_OF_REGEX = "\\d{4}-\\d{2}-\\d{2}T[^\\\"]+Z";

    private RateProviderPactContract() {
    }

    static PactDslJsonBody rateBody() {
        return new PactDslJsonBody()
                .stringMatcher("pair", PAIR_REGEX, EXAMPLE_PAIR)
                .decimalType("rate", EXAMPLE_RATE)
                .stringMatcher("asOf", AS_OF_REGEX, EXAMPLE_AS_OF);
    }

    static BigDecimal expectedRate() {
        return BigDecimal.valueOf(EXAMPLE_RATE);
    }
}
