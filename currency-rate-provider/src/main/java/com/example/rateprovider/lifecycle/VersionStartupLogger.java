package com.example.rateprovider.lifecycle;

import com.example.rateprovider.config.ProviderApplicationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;


@Component
public class VersionStartupLogger {

    private static final Logger log = LoggerFactory.getLogger(VersionStartupLogger.class);

    private final ProviderApplicationProperties properties;

    public VersionStartupLogger(ProviderApplicationProperties properties) {
        this.properties = properties;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logVersion() {
        log.info("Starting {} version {}", properties.getInstanceName(), properties.getApplicationVersion());
    }
}
