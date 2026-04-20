package com.example.rateprinter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;


@ConfigurationProperties(prefix = "printer")
public class PrinterApplicationProperties {

    private String zookeeperConnect = "localhost:2181";
    private Duration interval = Duration.ofSeconds(5);
    private String registryPath = "/services/currency-rate-provider";
    private String instanceName = "client";
    private String applicationVersion = "unknown";
    private String clientHeaderName = "X-Client-Name";
    private Duration zookeeperSessionTimeout = Duration.ofSeconds(10);
    private Duration zookeeperConnectTimeout = Duration.ofSeconds(5);
    private Duration httpConnectTimeout = Duration.ofSeconds(2);
    private Duration httpReadTimeout = Duration.ofSeconds(2);
    private Duration shutdownTimeout = Duration.ofSeconds(15);

    public String getZookeeperConnect() {
        return zookeeperConnect;
    }

    public void setZookeeperConnect(String zookeeperConnect) {
        this.zookeeperConnect = zookeeperConnect;
    }

    public Duration getInterval() {
        return interval;
    }

    public void setInterval(Duration interval) {
        this.interval = interval;
    }

    public String getRegistryPath() {
        return registryPath;
    }

    public void setRegistryPath(String registryPath) {
        this.registryPath = registryPath;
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

    public Duration getHttpConnectTimeout() {
        return httpConnectTimeout;
    }

    public void setHttpConnectTimeout(Duration httpConnectTimeout) {
        this.httpConnectTimeout = httpConnectTimeout;
    }

    public Duration getHttpReadTimeout() {
        return httpReadTimeout;
    }

    public void setHttpReadTimeout(Duration httpReadTimeout) {
        this.httpReadTimeout = httpReadTimeout;
    }

    public Duration getShutdownTimeout() {
        return shutdownTimeout;
    }

    public void setShutdownTimeout(Duration shutdownTimeout) {
        this.shutdownTimeout = shutdownTimeout;
    }
}
