package com.example.rateprovider;

import com.example.rateprovider.http.HttpRateServer;
import com.example.rateprovider.http.RateHttpHandler;
import com.example.rateprovider.registry.Registration;
import com.example.rateprovider.registry.ServiceInstance;
import com.example.rateprovider.registry.ServiceRegistry;
import com.example.rateprovider.registry.ZkServiceRegistry;
import com.example.rateprovider.service.ExchangeRateService;
import com.example.rateprovider.service.RateGenerationPolicy;
import com.example.rateprovider.service.RandomRateGenerationPolicy;
import com.example.rateprovider.util.JsonRateFormatter;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.util.Objects;


public final class CurrencyRateProviderApplication {

    private static final int DEFAULT_PORT = 8080;
    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PATH = "/api/rate";
    private static final String DEFAULT_ZK_CONNECT = "localhost:2181";
    private static final String DEFAULT_REGISTRY_PATH = "/services/currency-rate-provider";
    private static final Duration ZK_SESSION_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration ZK_CONNECT_TIMEOUT = Duration.ofSeconds(5);

    public static void main(String[] args) throws IOException {
        ProviderConfiguration config = ProviderConfiguration.fromArgs(args);

        HttpRateServer server = buildServer(config.port());
        ServiceRegistry registry = new ZkServiceRegistry(
                config.zkConnect(),
                config.registryPath(),
                ZK_SESSION_TIMEOUT,
                ZK_CONNECT_TIMEOUT
        );

        Registration registration = null;
        try {
            server.start();
            registration = registry.register(new ServiceInstance(
                    config.advertisedHost(),
                    config.port(),
                    DEFAULT_PATH
            ));
        } catch (IOException e) {
            server.stop();
            closeQuietly(registry);
            throw e;
        }

        addShutdownHook(server, registration, registry);
        System.out.printf("Currency rate provider started on %s, endpoint http://%s:%d%s%n",
                config.zkConnect(),
                config.advertisedHost(),
                config.port(),
                DEFAULT_PATH);
    }

    private static HttpRateServer buildServer(int port) throws IOException {
        RateGenerationPolicy generationPolicy = new RandomRateGenerationPolicy(
                new BigDecimal("77.50"),
                new BigDecimal("3.75")
        );
        ExchangeRateService rateService = new ExchangeRateService(
                "USD",
                "RUB",
                generationPolicy,
                Clock.systemUTC()
        );
        JsonRateFormatter formatter = new JsonRateFormatter();
        RateHttpHandler handler = new RateHttpHandler(rateService, formatter);
        return new HttpRateServer(port, DEFAULT_PATH, handler);
    }

    private static void addShutdownHook(HttpRateServer server, Registration registration, ServiceRegistry registry) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            closeQuietly(registration);
            closeQuietly(registry);
            server.stop();
        }));
    }

    private static void closeQuietly(AutoCloseable closeable) {
        if (closeable == null) {
            return;
        }
        try {
            closeable.close();
        } catch (Exception e) {
            System.err.printf("Shutdown resource close failed: %s%n", e.getMessage());
        }
    }

    private static final class ProviderConfiguration {
        private final int port;
        private final String advertisedHost;
        private final String zkConnect;
        private final String registryPath;

        private ProviderConfiguration(int port, String advertisedHost, String zkConnect, String registryPath) {
            this.port = port;
            this.advertisedHost = Objects.requireNonNull(advertisedHost, "advertisedHost");
            this.zkConnect = Objects.requireNonNull(zkConnect, "zkConnect");
            this.registryPath = Objects.requireNonNull(registryPath, "registryPath");
        }

        private static ProviderConfiguration fromArgs(String[] args) {
            String[] safeArgs = args == null ? new String[0] : args;
            int port = parsePort(safeArgs);
            String host = parseStringArg(safeArgs, 1, DEFAULT_HOST);
            String zkConnect = parseStringArg(safeArgs, 2, DEFAULT_ZK_CONNECT);
            String registryPath = parseStringArg(safeArgs, 3, DEFAULT_REGISTRY_PATH);
            return new ProviderConfiguration(port, host, zkConnect, registryPath);
        }

        private static int parsePort(String[] args) {
            if (args.length < 1) {
                return DEFAULT_PORT;
            }
            try {
                return Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.printf("Invalid port '%s', using default %d%n", args[0], DEFAULT_PORT);
                return DEFAULT_PORT;
            }
        }

        private static String parseStringArg(String[] args, int index, String defaultValue) {
            if (args.length <= index) {
                return defaultValue;
            }
            String value = args[index];
            if (value == null || value.isBlank()) {
                return defaultValue;
            }
            return value;
        }

        private int port() {
            return port;
        }

        private String advertisedHost() {
            return advertisedHost;
        }

        private String zkConnect() {
            return zkConnect;
        }

        private String registryPath() {
            return registryPath;
        }
    }
}
