
package com.networkscanner.model;

public class ScanResult {

    private String targetHost;
    private int port;
    private ScanStatus status;
    private long durationNanos;
    private String serviceName;

    public ScanResult(
            String targetHost,
            int port,
            ScanStatus status,
            long durationNanos,
            String serviceName) {

        this.targetHost = targetHost;
        this.port = port;
        this.status = status;
        this.durationNanos = durationNanos;
        this.serviceName = serviceName;
    }

    public String getTargetHost() {
        return targetHost;
    }

    public int getPort() {
        return port;
    }

    public ScanStatus getStatus() {
        return status;
    }

    public long getDurationNanos() {
        return durationNanos;
    }

    public double getDurationMillis() {
        return durationNanos / 1_000_000.0;
    }

    public String getServiceName() {
        return serviceName;
    }

    public boolean isOpen() {
        return status == ScanStatus.OPEN;
    }

    @Override
    public String toString() {

        return "Host: " + targetHost +
                ", Port: " + port +
                ", Status: " + status +
                ", Service: " + serviceName +
                ", Duration: " + getDurationMillis() + " ms";
    }
}
