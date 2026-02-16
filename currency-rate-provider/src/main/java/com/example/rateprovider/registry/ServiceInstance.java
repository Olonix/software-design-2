package com.example.rateprovider.registry;

import java.net.URI;
import java.util.Objects;


public final class ServiceInstance {
    private final String host;
    private final int port;
    private final String path;

    public ServiceInstance(String host, int port, String path) {
        this.host = Objects.requireNonNull(host, "host");
        this.port = port;
        this.path = Objects.requireNonNull(path, "path");
    }

    public URI endpoint() {
        return URI.create(String.format("http://%s:%d%s", host, port, path));
    }
}
