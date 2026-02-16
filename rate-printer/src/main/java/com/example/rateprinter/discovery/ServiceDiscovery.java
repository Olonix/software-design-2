package com.example.rateprinter.discovery;

import java.io.IOException;
import java.net.URI;
import java.util.List;


public interface ServiceDiscovery extends AutoCloseable {
    void start() throws IOException;

    List<URI> endpoints();

    @Override
    void close() throws IOException;
}
