package com.example.rateprinter.client;

import com.example.rateprinter.client.dto.RateSnapshot;
import com.example.rateprinter.discovery.ServiceDiscovery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.util.List;
import java.util.Objects;


public final class LoadBalancedRateClient implements RateClient {

    private static final Logger log = LoggerFactory.getLogger(LoadBalancedRateClient.class);

    private final ServiceDiscovery discovery;
    private final EndpointLoadBalancer loadBalancer;
    private final EndpointRateClient endpointClient;

    public LoadBalancedRateClient(ServiceDiscovery discovery,
                                  EndpointLoadBalancer loadBalancer,
                                  EndpointRateClient endpointClient) {
        this.discovery = Objects.requireNonNull(discovery, "discovery");
        this.loadBalancer = Objects.requireNonNull(loadBalancer, "loadBalancer");
        this.endpointClient = Objects.requireNonNull(endpointClient, "endpointClient");
    }

    @Override
    public RateSnapshot fetch() {
        List<URI> endpoints = discovery.endpoints();
        if (endpoints.isEmpty()) {
            log.warn("No provider instances discovered in ZooKeeper");
            return null;
        }
        for (int attempt = 0; attempt < endpoints.size(); attempt++) {
            URI endpoint = loadBalancer.select(endpoints);
            if (endpoint == null) {
                return null;
            }
            RateSnapshot snapshot = endpointClient.fetch(endpoint);
            if (snapshot != null) {
                return snapshot;
            }
        }
        return null;
    }
}
