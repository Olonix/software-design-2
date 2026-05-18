package com.example.rateprovider.registry;

import java.io.IOException;


public interface ServiceRegistry extends AutoCloseable {
    Registration register(ServiceInstance instance) throws IOException;

    @Override
    void close() throws IOException;
}
