
package com.networkscanner.model;

public class ScanResult {

    private String targetHost;
    private int port;
    private boolean open;
    private long durationNanos;
    private String serviceName;

    public ScanResult(String targetHost, int port, boolean open,
                      long durationNanos, String serviceName) {

        this.targetHost = targetHost;
        this.port = port;
        this.open = open;
        this.durationNanos = durationNanos;
        this.serviceName = serviceName;
    }

    public String getTargetHost() {
        return targetHost;
    }

    public int getPort() {
        return port;
    }

    public boolean isOpen() {
        return open;
    }

    public long getDurationNanos() {
        return durationNanos;
    }

    public String getServiceName() {
        return serviceName;
    }

    public double getDurationMillis() {
        return durationNanos / 1_000_000.0;
    }

    public String getStatus() {
        return open ? "OPEN" : "CLOSED";
    }

    @Override
    public String toString() {
        return "ScanResult{" +
                "targetHost='" + targetHost + '\'' +
                ", port=" + port +
                ", status='" + getStatus() + '\'' +
                ", durationMillis=" + getDurationMillis() +
                ", serviceName='" + serviceName + '\'' +
                '}';
    }
}
