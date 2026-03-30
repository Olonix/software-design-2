package com.example.rateprovider.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;


@ConfigurationProperties(prefix = "provider")
public class ProviderApplicationProperties {

    private String advertisedHost = "localhost";
    private String registryPath = "/services/currency-rate-provider";
    private String endpointPath = "/api/rate";
    private String instanceName = "service";
    private String applicationVersion = "unknown";
    private String clientHeaderName = "X-Client-Name";
    private String zookeeperConnect = "localhost:2181";
    private Duration zookeeperSessionTimeout = Duration.ofSeconds(10);
    private Duration zookeeperConnectTimeout = Duration.ofSeconds(5);

    public String getAdvertisedHost() {
        return advertisedHost;
    }

    public void setAdvertisedHost(String advertisedHost) {
        this.advertisedHost = advertisedHost;
    }

    public String getRegistryPath() {
        return registryPath;
    }

    public void setRegistryPath(String registryPath) {
        this.registryPath = registryPath;
    }

    public String getEndpointPath() {
        return endpointPath;
    }

    public void setEndpointPath(String endpointPath) {
        this.endpointPath = endpointPath;
    }

    public String getInstanceName() {
        return instanceName;
    }

    public void setInstanceName(String instanceName) {
        this.instanceName = instanceName;
    }

    public String getApplicationVersion() {
        return applicationVersion;
    }

    public void setApplicationVersion(String applicationVersion) {
        this.applicationVersion = applicationVersion;
    }

    public String getClientHeaderName() {
        return clientHeaderName;
    }

    public void setClientHeaderName(String clientHeaderName) {
        this.clientHeaderName = clientHeaderName;
    }

    public String getZookeeperConnect() {
        return zookeeperConnect;
    }

    public void setZookeeperConnect(String zookeeperConnect) {
        this.zookeeperConnect = zookeeperConnect;
    }

    public Duration getZookeeperSessionTimeout() {
        return zookeeperSessionTimeout;
    }

    public void setZookeeperSessionTimeout(Duration zookeeperSessionTimeout) {
        this.zookeeperSessionTimeout = zookeeperSessionTimeout;
    }

    public Duration getZookeeperConnectTimeout() {
        return zookeeperConnectTimeout;
    }

    public void setZookeeperConnectTimeout(Duration zookeeperConnectTimeout) {
        this.zookeeperConnectTimeout = zookeeperConnectTimeout;
    }
}
