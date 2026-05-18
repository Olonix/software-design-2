package com.example.rateprinter.client;

import java.net.URI;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;


public final class RoundRobinEndpointLoadBalancer implements EndpointLoadBalancer {
    private final AtomicInteger nextIndex = new AtomicInteger(0);

    @Override
    public URI select(List<URI> endpoints) {
        if (endpoints == null || endpoints.isEmpty()) {
            return null;
        }
        int index = Math.floorMod(nextIndex.getAndIncrement(), endpoints.size());
        return endpoints.get(index);
    }
}
