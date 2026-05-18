package com.example.rateprovider.config;

import com.example.rateprovider.metrics.ProviderMetrics;
import com.example.rateprovider.registry.ServiceRegistry;
import com.example.rateprovider.registry.ZkServiceRegistry;
import com.example.rateprovider.service.ExchangeRateService;
import com.example.rateprovider.service.ProviderRequestService;
import com.example.rateprovider.service.RandomRateGenerationPolicy;
import com.example.rateprovider.service.RateGenerationPolicy;
import com.example.rateprovider.web.ClientNameResolver;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.Clock;


@Configuration
public class ProviderCoreConfiguration {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public RateGenerationPolicy rateGenerationPolicy() {
        return new RandomRateGenerationPolicy(
                new BigDecimal("77.50"),
                new BigDecimal("3.75")
        );
    }

    @Bean
    public ExchangeRateService exchangeRateService(RateGenerationPolicy rateGenerationPolicy, Clock clock) {
        return new ExchangeRateService("USD", "RUB", rateGenerationPolicy, clock);
    }

    @Bean
    public ProviderMetrics providerMetrics(MeterRegistry meterRegistry) {
        return new ProviderMetrics(meterRegistry);
    }

    @Bean
    public ProviderRequestService providerRequestService(ExchangeRateService exchangeRateService,
                                                         ProviderMetrics providerMetrics) {
        return new ProviderRequestService(exchangeRateService, providerMetrics);
    }

    @Bean
    public ServiceRegistry serviceRegistry(ProviderApplicationProperties properties) {
        return new ZkServiceRegistry(
                properties.getZookeeperConnect(),
                properties.getRegistryPath(),
                properties.getZookeeperSessionTimeout(),
                properties.getZookeeperConnectTimeout()
        );
    }

    @Bean
    public ClientNameResolver clientNameResolver(ProviderApplicationProperties properties) {
        return new ClientNameResolver(properties.getClientHeaderName());
    }
}
