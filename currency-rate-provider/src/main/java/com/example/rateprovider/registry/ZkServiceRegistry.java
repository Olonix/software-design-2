package com.example.rateprovider.registry;

import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.KeeperException;
import org.apache.zookeeper.WatchedEvent;
import org.apache.zookeeper.Watcher;
import org.apache.zookeeper.ZooDefs;
import org.apache.zookeeper.ZooKeeper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;


public final class ZkServiceRegistry implements ServiceRegistry, Watcher {

    private static final Logger log = LoggerFactory.getLogger(ZkServiceRegistry.class);
    private static final String NODE_PREFIX = "instance-";
    private static final byte[] EMPTY_BYTES = new byte[0];

    private final String connectString;
    private final String servicePath;
    private final Duration sessionTimeout;
    private final Duration connectTimeout;

    private final CountDownLatch connectedSignal = new CountDownLatch(1);
    private ZooKeeper zooKeeper;

    public ZkServiceRegistry(String connectString,
                             String servicePath,
                             Duration sessionTimeout,
                             Duration connectTimeout) {
        this.connectString = Objects.requireNonNull(connectString, "connectString");
        this.servicePath = normalizePath(servicePath);
        this.sessionTimeout = Objects.requireNonNull(sessionTimeout, "sessionTimeout");
        this.connectTimeout = Objects.requireNonNull(connectTimeout, "connectTimeout");
    }

    @Override
    public synchronized Registration register(ServiceInstance instance) throws IOException {
        Objects.requireNonNull(instance, "instance");
        ensureConnected();
        ensurePathExists(servicePath);

        String path = createInstanceNode(instance);
        return new ZkNodeRegistration(zooKeeper, path);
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
    }

    private void ensureConnected() throws IOException {
        if (zooKeeper == null) {
            zooKeeper = new ZooKeeper(connectString, (int) sessionTimeout.toMillis(), this);
        }
        try {
            if (!connectedSignal.await(connectTimeout.toMillis(), TimeUnit.MILLISECONDS)) {
                throw new IOException("ZooKeeper connect timeout to " + connectString);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("ZooKeeper connect interrupted", e);
        }
    }

    private void ensurePathExists(String path) throws IOException {
        String[] parts = path.substring(1).split("/");
        StringBuilder currentPath = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }
            currentPath.append('/').append(part);
            createPersistentNodeIfAbsent(currentPath.toString());
        }
    }

    private void createPersistentNodeIfAbsent(String path) throws IOException {
        try {
            if (zooKeeper.exists(path, false) == null) {
                zooKeeper.create(path, EMPTY_BYTES, ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.PERSISTENT);
            }
        } catch (KeeperException.NodeExistsException ignored) {
            //
        } catch (KeeperException | InterruptedException e) {
            handleKeeperException("Failed to create node " + path, e);
        }
    }

    private String createInstanceNode(ServiceInstance instance) throws IOException {
        String nodePath = servicePath + "/" + NODE_PREFIX;
        byte[] payload = instance.endpoint().toString().getBytes(StandardCharsets.UTF_8);
        try {
            return zooKeeper.create(nodePath, payload, ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.EPHEMERAL_SEQUENTIAL);
        } catch (KeeperException | InterruptedException e) {
            handleKeeperException("Failed to create ephemeral node under " + nodePath, e);
            return "";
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

    private static final class ZkNodeRegistration implements Registration {
        private final ZooKeeper zooKeeper;
        private final String nodePath;

        private ZkNodeRegistration(ZooKeeper zooKeeper, String nodePath) {
            this.zooKeeper = Objects.requireNonNull(zooKeeper, "zooKeeper");
            this.nodePath = Objects.requireNonNull(nodePath, "nodePath");
        }

        @Override
        public void close() {
            try {
                zooKeeper.delete(nodePath, -1);
            } catch (KeeperException.NoNodeException ignored) {
                // 
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (KeeperException e) {
                log.warn("Failed to delete ZooKeeper node {}: {}", nodePath, e.getMessage());
            }
        }
    }
}
