package com.example.rateprovider.contract;


final class RateProviderPactContract {

    static final String PROVIDER_NAME = "currency-rate-provider";
    static final String RATE_AVAILABLE_STATE = "rate is available";
    static final String RATE_PATH = "/api/rate";
    static final String PROVIDER_HOST = "localhost";
    static final int PROVIDER_PORT = 8099;

    private RateProviderPactContract() {
    }
}
