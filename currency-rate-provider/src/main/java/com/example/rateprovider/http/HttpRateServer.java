package com.example.rateprovider.http;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public final class HttpRateServer {

    private final HttpServer httpServer;

    public HttpRateServer(int port, String path, RateHttpHandler handler) throws IOException {
        this.httpServer = HttpServer.create(new InetSocketAddress(port), 0);
        httpServer.createContext(path, handler);
        httpServer.setExecutor(Executors.newFixedThreadPool(4));
    }

    public void start() {
        httpServer.start();
    }

    public void stop() {
        httpServer.stop(0);
        shutdownExecutor();
    }

    private void shutdownExecutor() {
        Executor executor = httpServer.getExecutor();
        if (executor instanceof ExecutorService) {
            ((ExecutorService) executor).shutdownNow();
        }
    }
}
