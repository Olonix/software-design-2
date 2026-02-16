package com.example.rateprinter.client;

import java.net.URI;
import java.util.List;


public interface EndpointLoadBalancer {
    URI select(List<URI> endpoints);
}
