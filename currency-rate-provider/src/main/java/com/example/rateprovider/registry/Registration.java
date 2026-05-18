package com.example.rateprovider.registry;


public interface Registration extends AutoCloseable {
    @Override
    void close();
}
