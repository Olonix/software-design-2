package com.example.rateprovider.lifecycle;

import com.example.rateprovider.config.ProviderApplicationProperties;
import com.example.rateprovider.registry.Registration;
import com.example.rateprovider.registry.ServiceInstance;
import com.example.rateprovider.registry.ServiceRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.server.WebServer;
import org.springframework.boot.web.servlet.context.ServletWebServerInitializedEvent;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;


class ServiceRegistryLifecycleTest {

    @Test
    void unregistersInstanceBeforeClosingRegistry() throws IOException {
        ProviderApplicationProperties properties = new ProviderApplicationProperties();
        properties.setInstanceName("service1");
        properties.setAdvertisedHost("localhost");
        properties.setEndpointPath("/api/rate");

        TestServiceRegistry serviceRegistry = new TestServiceRegistry();
        ServiceRegistryLifecycle lifecycle = new ServiceRegistryLifecycle(properties, serviceRegistry);

        lifecycle.register(new ServletWebServerInitializedEvent(new StubWebServer(8080), new ServletWebServerApplicationContext()));
        lifecycle.unregisterOnShutdown();
        lifecycle.close();

        assertEquals(1, serviceRegistry.registrationCloseCount);
        assertEquals(1, serviceRegistry.registryCloseCount);
    }

    private static final class TestServiceRegistry implements ServiceRegistry {
        private int registrationCloseCount;
        private int registryCloseCount;

        @Override
        public Registration register(ServiceInstance instance) {
            return () -> registrationCloseCount++;
        }

        @Override
        public void close() {
            registryCloseCount++;
        }
    }

    private static final class StubWebServer implements WebServer {
        private final int port;

        private StubWebServer(int port) {
            this.port = port;
        }

        @Override
        public void start() {
            //
        }

        @Override
        public void stop() {
            //
        }

        @Override
        public int getPort() {
            return port;
        }
    }
}
