package com.example.rateprinter.lifecycle;

import com.example.rateprinter.discovery.ServiceDiscovery;
import com.example.rateprinter.service.RatePrinterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import java.io.IOException;


@Component
public class ServiceDiscoveryLifecycle {

    private static final Logger log = LoggerFactory.getLogger(ServiceDiscoveryLifecycle.class);

    private final ServiceDiscovery serviceDiscovery;
    private final RatePrinterService ratePrinterService;

    public ServiceDiscoveryLifecycle(ServiceDiscovery serviceDiscovery,
                                     RatePrinterService ratePrinterService) {
        this.serviceDiscovery = serviceDiscovery;
        this.ratePrinterService = ratePrinterService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() throws IOException {
        serviceDiscovery.start();
        ratePrinterService.start();
    }

    @PreDestroy
    public void stop() {
        ratePrinterService.stop();
        closeDiscovery();
    }

    private void closeDiscovery() {
        try {
            serviceDiscovery.close();
        } catch (IOException exception) {
            log.warn("Failed to close service discovery: {}", exception.getMessage());
        }
    }
}
