package com.example.rateprinter.contract;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import com.example.rateprinter.client.EndpointRateClient;
import com.example.rateprinter.client.HttpRateClient;
import com.example.rateprinter.client.dto.RateSnapshot;
import com.example.rateprinter.util.RateParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.net.URI;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(
        providerName = RateProviderPactContract.PROVIDER_NAME,
        pactVersion = PactSpecVersion.V3
)
final class RateProviderPactConsumerTest {

    @Pact(consumer = RateProviderPactContract.CONSUMER_NAME)
    public RequestResponsePact requestCurrentRatePact(PactDslWithProvider builder) {
        return builder
                .given(RateProviderPactContract.RATE_AVAILABLE_STATE)
                .uponReceiving("a request for current currency rate")
                .path(RateProviderPactContract.RATE_PATH)
                .method("GET")
                .headers(requestHeaders())
                .willRespondWith()
                .status(200)
                .headers(responseHeaders())
                .body(RateProviderPactContract.rateBody())
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "requestCurrentRatePact")
    void fetchParsesPactResponse(MockServer mockServer) {
        RateSnapshot snapshot = rateClient().fetch(rateEndpoint(mockServer));
        assertSnapshot(snapshot);
    }

    private EndpointRateClient rateClient() {
        return new HttpRateClient(new RateParser());
    }

    private URI rateEndpoint(MockServer mockServer) {
        return URI.create(mockServer.getUrl() + RateProviderPactContract.RATE_PATH);
    }

    private Map<String, String> requestHeaders() {
        return Collections.singletonMap("Accept", "application/json");
    }

    private Map<String, String> responseHeaders() {
        return Collections.singletonMap("Content-Type", "application/json; charset=utf-8");
    }

    private void assertSnapshot(RateSnapshot snapshot) {
        assertNotNull(snapshot);
        assertEquals(RateProviderPactContract.EXAMPLE_PAIR, snapshot.pair());
        assertEquals(0, RateProviderPactContract.expectedRate().compareTo(snapshot.rate()));
        assertEquals(RateProviderPactContract.EXAMPLE_AS_OF, snapshot.asOf());
    }
}
