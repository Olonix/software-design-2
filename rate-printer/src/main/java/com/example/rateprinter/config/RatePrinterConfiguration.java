package com.example.rateprinter.config;

import com.example.rateprinter.client.HttpRateClient;
import com.example.rateprinter.client.LoadBalancedRateClient;
import com.example.rateprinter.client.RateClient;
import com.example.rateprinter.client.RoundRobinEndpointLoadBalancer;
import com.example.rateprinter.discovery.ServiceDiscovery;
import com.example.rateprinter.discovery.ZkServiceDiscovery;
import com.example.rateprinter.service.RatePrinterService;
import com.example.rateprinter.util.RateParser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;


@Configuration
public class RatePrinterConfiguration {

    private static final Duration ZK_SESSION_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration ZK_CONNECT_TIMEOUT = Duration.ofSeconds(5);

    @Bean
    public RateParser rateParser() {
        return new RateParser();
    }

    @Bean
    public ServiceDiscovery serviceDiscovery(PrinterApplicationProperties properties) {
        return new ZkServiceDiscovery(
                properties.getZookeeperConnect(),
                properties.getRegistryPath(),
                ZK_SESSION_TIMEOUT,
                ZK_CONNECT_TIMEOUT
        );
    }

    @Bean
    public HttpRateClient httpRateClient(RateParser rateParser,
                                         PrinterApplicationProperties properties) {
        return new HttpRateClient(rateParser, properties.getInstanceName(), properties.getClientHeaderName());
    }

    @Bean
    public RateClient rateClient(ServiceDiscovery serviceDiscovery, HttpRateClient httpRateClient) {
        return new LoadBalancedRateClient(
                serviceDiscovery,
                new RoundRobinEndpointLoadBalancer(),
                httpRateClient
        );
    }

    @Bean
    public RatePrinterService ratePrinterService(RateClient rateClient, PrinterApplicationProperties properties) {
        return new RatePrinterService(rateClient, properties.getInterval());
    }
}
