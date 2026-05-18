package com.example.rateprinter.discovery;

import org.apache.zookeeper.KeeperException;
import org.apache.zookeeper.WatchedEvent;
import org.apache.zookeeper.Watcher;
import org.apache.zookeeper.ZooKeeper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;


public final class ZkServiceDiscovery implements ServiceDiscovery, Watcher {

    private static final Logger log = LoggerFactory.getLogger(ZkServiceDiscovery.class);

    private final String connectString;
    private final String servicePath;
    private final Duration sessionTimeout;
    private final Duration connectTimeout;

    private final CountDownLatch connectedSignal = new CountDownLatch(1);
    private final AtomicReference<List<URI>> endpoints = new AtomicReference<>(Collections.emptyList());
    private ZooKeeper zooKeeper;

    public ZkServiceDiscovery(String connectString,
                              String servicePath,
                              Duration sessionTimeout,
                              Duration connectTimeout) {
        this.connectString = Objects.requireNonNull(connectString, "connectString");
        this.servicePath = normalizePath(servicePath);
        this.sessionTimeout = Objects.requireNonNull(sessionTimeout, "sessionTimeout");
        this.connectTimeout = Objects.requireNonNull(connectTimeout, "connectTimeout");
    }

    @Override
    public synchronized void start() throws IOException {
        if (zooKeeper != null) {
            return;
        }
        zooKeeper = new ZooKeeper(connectString, (int) sessionTimeout.toMillis(), this);
        awaitConnection();
        refreshEndpointsWithWatch();
    }

    @Override
    public List<URI> endpoints() {
        return endpoints.get();
    }

    @Override
    public synchronized void close() throws IOException {
        if (zooKeeper == null) {
            return;
        }
        try {
            zooKeeper.close();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("ZooKeeper close interrupted", e);
        } finally {
            zooKeeper = null;
        }
    }

    @Override
    public void process(WatchedEvent event) {
        if (event.getState() == Event.KeeperState.SyncConnected) {
            connectedSignal.countDown();
        }
        if (event.getType() == Event.EventType.NodeChildrenChanged && servicePath.equals(event.getPath())) {
            refreshSilently();
            return;
        }
        if (event.getType() == Event.EventType.NodeCreated && servicePath.equals(event.getPath())) {
            refreshSilently();
            return;
        }
        if (event.getType() == Event.EventType.NodeDeleted && servicePath.equals(event.getPath())) {
            refreshSilently();
        }
    }

    private void awaitConnection() throws IOException {
        try {
            if (!connectedSignal.await(connectTimeout.toMillis(), TimeUnit.MILLISECONDS)) {
                throw new IOException("ZooKeeper connect timeout to " + connectString);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("ZooKeeper connect interrupted", e);
        }
    }

    private void refreshSilently() {
        try {
            refreshEndpointsWithWatch();
        } catch (IOException e) {
            log.warn("Service discovery refresh failed: {}", e.getMessage());
        }
    }

    private synchronized void refreshEndpointsWithWatch() throws IOException {
        if (zooKeeper == null) {
            endpoints.set(Collections.emptyList());
            return;
        }
        List<String> children = loadChildrenWithWatch();
        List<URI> discovered = resolveEndpoints(children);
        endpoints.set(Collections.unmodifiableList(discovered));
    }

    private List<String> loadChildrenWithWatch() throws IOException {
        try {
            if (zooKeeper.exists(servicePath, this) == null) {
                return Collections.emptyList();
            }
            List<String> children = zooKeeper.getChildren(servicePath, this);
            children.sort(Comparator.naturalOrder());
            return children;
        } catch (KeeperException | InterruptedException e) {
            handleKeeperException("Failed to read children from " + servicePath, e);
            return Collections.emptyList();
        }
    }

    private List<URI> resolveEndpoints(List<String> children) throws IOException {
        List<URI> result = new ArrayList<>();
        for (String child : children) {
            URI endpoint = loadEndpoint(servicePath + "/" + child);
            if (endpoint != null) {
                result.add(endpoint);
            }
        }
        return result;
    }

    private URI loadEndpoint(String childPath) throws IOException {
        try {
            byte[] data = zooKeeper.getData(childPath, false, null);
            String value = new String(data, StandardCharsets.UTF_8);
            return URI.create(value);
        } catch (KeeperException.NoNodeException ignored) {
            return null;
        } catch (KeeperException | InterruptedException | IllegalArgumentException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            if (e instanceof KeeperException || e instanceof InterruptedException) {
                handleKeeperException("Failed to read node " + childPath, e);
            }
            log.warn("Ignoring invalid endpoint at {}: {}", childPath, e.getMessage());
            return null;
        }
    }

    private void handleKeeperException(String message, Exception e) throws IOException {
        if (e instanceof InterruptedException) {
            Thread.currentThread().interrupt();
        }
        throw new IOException(message, e);
    }

    private String normalizePath(String path) {
        String value = Objects.requireNonNull(path, "servicePath").trim();
        if (value.isEmpty() || "/".equals(value)) {
            throw new IllegalArgumentException("servicePath must not be root");
        }
        return value.startsWith("/") ? value : "/" + value;
    }
}
