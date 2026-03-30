package com.example.rateprovider.contract;

import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junitsupport.IgnoreNoPactsToVerify;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;


@Provider(RateProviderPactContract.PROVIDER_NAME)
@PactBroker(url = "${pactbroker.url}")
@IgnoreNoPactsToVerify
@EnabledIfSystemProperty(named = "pactbroker.url", matches = "https?://.+")
final class RateProviderPactVerificationTest {

    private static ProviderPactTestServer testServer;

    @BeforeAll
    static void startServer() throws IOException {
        testServer = ProviderPactTestServer.start();
    }

    @AfterAll
    static void stopServer() {
        closeServer();
    }

    @BeforeEach
    void configureTarget(PactVerificationContext context) {
        if (context == null) {
            return;
        }
        context.setTarget(httpTarget());
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verifyPact(PactVerificationContext context) {
        if (context == null) {
            return;
        }
        context.verifyInteraction();
    }

    @State(RateProviderPactContract.RATE_AVAILABLE_STATE)
    void rateIsAvailable() {
    }

    private static HttpTestTarget httpTarget() {
        return new HttpTestTarget(
                RateProviderPactContract.PROVIDER_HOST,
                RateProviderPactContract.PROVIDER_PORT,
                "/"
        );
    }

    private static void closeServer() {
        if (testServer == null) {
            return;
        }
        testServer.close();
    }
}
