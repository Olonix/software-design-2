package com.example.rateprovider.lifecycle;

import com.example.rateprovider.config.ProviderApplicationProperties;
import com.example.rateprovider.registry.Registration;
import com.example.rateprovider.registry.ServiceInstance;
import com.example.rateprovider.registry.ServiceRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import java.io.IOException;


@Component
public class ServiceRegistryLifecycle {

    private static final Logger log = LoggerFactory.getLogger(ServiceRegistryLifecycle.class);

    private final ProviderApplicationProperties properties;
    private final ServiceRegistry serviceRegistry;
    private Registration registration;

    public ServiceRegistryLifecycle(ProviderApplicationProperties properties,
                                    ServiceRegistry serviceRegistry) {
        this.properties = properties;
        this.serviceRegistry = serviceRegistry;
    }

    @EventListener(WebServerInitializedEvent.class)
    public synchronized void register(WebServerInitializedEvent event) throws IOException {
        if (registration != null) {
            return;
        }
        ServiceInstance instance = createInstance(event.getWebServer().getPort());
        registration = serviceRegistry.register(instance);
        log.info("Registered provider instance {} at {}", properties.getInstanceName(), instance.endpoint());
    }

    @EventListener(ContextClosedEvent.class)
    public synchronized void unregisterOnShutdown() {
        closeRegistration();
    }

    @PreDestroy
    public synchronized void close() {
        closeRegistration();
        closeRegistry();
    }

    private ServiceInstance createInstance(int port) {
        return new ServiceInstance(
                properties.getAdvertisedHost(),
                port,
                properties.getEndpointPath()
        );
    }

    private void closeRegistration() {
        if (registration == null) {
            return;
        }
        log.info("Unregistering provider instance {}", properties.getInstanceName());
        closeQuietly(registration);
        registration = null;
    }

    private void closeRegistry() {
        closeQuietly(serviceRegistry);
    }

    private void closeQuietly(AutoCloseable closeable) {
        if (closeable == null) {
            return;
        }
        try {
            closeable.close();
        } catch (Exception e) {
            log.warn("Resource shutdown failed: {}", e.getMessage());
        }
    }
}
