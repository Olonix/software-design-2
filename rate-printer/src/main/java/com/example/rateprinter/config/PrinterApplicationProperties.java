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
}
