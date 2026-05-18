package com.example.rateprinter.client;

import com.example.rateprinter.client.dto.RateSnapshot;

import java.net.URI;


public interface EndpointRateClient {
    RateSnapshot fetch(URI endpoint);
}
