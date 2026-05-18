package com.example.rateprinter.client;

import com.example.rateprinter.client.dto.RateSnapshot;


public interface RateClient {
    RateSnapshot fetch();
}
