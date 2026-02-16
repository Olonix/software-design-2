package com.example.rateprinter;

import com.example.rateprinter.client.HttpRateClient;
import com.example.rateprinter.client.LoadBalancedRateClient;
import com.example.rateprinter.client.RateClient;
import com.example.rateprinter.client.RoundRobinEndpointLoadBalancer;
import com.example.rateprinter.discovery.ServiceDiscovery;
import com.example.rateprinter.discovery.ZkServiceDiscovery;
import com.example.rateprinter.service.RatePrinterService;
import com.example.rateprinter.util.RateParser;

import java.io.IOException;
import java.time.Duration;
import java.util.Objects;


public final class RatePrinterApplication {

    private static final Duration DEFAULT_INTERVAL = Duration.ofSeconds(5);
    private static final String DEFAULT_ZK_CONNECT = "localhost:2181";
    private static final String DEFAULT_REGISTRY_PATH = "/services/currency-rate-provider";
    private static final Duration ZK_SESSION_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration ZK_CONNECT_TIMEOUT = Duration.ofSeconds(5);

    public static void main(String[] args) {
        PrinterConfiguration config = PrinterConfiguration.fromArgs(args);

        RateParser parser = new RateParser();
        ServiceDiscovery discovery = new ZkServiceDiscovery(
                config.zkConnect(),
                config.registryPath(),
                ZK_SESSION_TIMEOUT,
                ZK_CONNECT_TIMEOUT
        );
        RateClient client = new LoadBalancedRateClient(
                discovery,
                new RoundRobinEndpointLoadBalancer(),
                new HttpRateClient(parser)
        );
        RatePrinterService printerService = new RatePrinterService(client, config.interval());

        start(discovery, printerService);
        addShutdownHook(printerService, discovery);
    }

    private static void start(ServiceDiscovery discovery, RatePrinterService printerService) {
        try {
            discovery.start();
        } catch (IOException e) {
            throw new IllegalStateException("Unable to start service discovery", e);
        }
        printerService.start();
    }

    private static void addShutdownHook(RatePrinterService printerService, ServiceDiscovery discovery) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            printerService.stop();
            closeQuietly(discovery);
        }));
    }

    private static void closeQuietly(AutoCloseable closeable) {
        try {
            closeable.close();
        } catch (Exception e) {
            System.err.printf("Failed to close resource: %s%n", e.getMessage());
        }
    }

    private static final class PrinterConfiguration {
        private final String zkConnect;
        private final Duration interval;
        private final String registryPath;

        private PrinterConfiguration(String zkConnect, Duration interval, String registryPath) {
            this.zkConnect = Objects.requireNonNull(zkConnect, "zkConnect");
            this.interval = Objects.requireNonNull(interval, "interval");
            this.registryPath = Objects.requireNonNull(registryPath, "registryPath");
        }

        private static PrinterConfiguration fromArgs(String[] args) {
            String[] safeArgs = args == null ? new String[0] : args;
            String zkConnect = parseStringArg(safeArgs, 0, DEFAULT_ZK_CONNECT);
            Duration interval = parseInterval(safeArgs);
            String registryPath = parseStringArg(safeArgs, 2, DEFAULT_REGISTRY_PATH);
            return new PrinterConfiguration(zkConnect, interval, registryPath);
        }

        private static Duration parseInterval(String[] args) {
            if (args.length < 2) {
                return DEFAULT_INTERVAL;
            }
            try {
                long seconds = Long.parseLong(args[1]);
                return Duration.ofSeconds(Math.max(1, seconds));
            } catch (NumberFormatException ignored) {
                System.err.printf("Invalid interval '%s', using default %d seconds%n", args[1], DEFAULT_INTERVAL.getSeconds());
            }
            return DEFAULT_INTERVAL;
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

        private String zkConnect() {
            return zkConnect;
        }

        private Duration interval() {
            return interval;
        }

        private String registryPath() {
            return registryPath;
        }
    }
}
