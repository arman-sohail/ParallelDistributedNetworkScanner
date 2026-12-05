
package com.networkscanner.model;

public class ScanTask {

    private String targetHost;
    private int port;
    private int timeoutMillis;

    public ScanTask(String targetHost, int port, int timeoutMillis) {
        this.targetHost = targetHost;
        this.port = port;
        this.timeoutMillis = timeoutMillis;
    }

    public String getTargetHost() {
        return targetHost;
    }

    public int getPort() {
        return port;
    }

    public int getTimeoutMillis() {
        return timeoutMillis;
    }

    @Override
    public String toString() {
        return "ScanTask{" +
                "targetHost='" + targetHost + '\'' +
                ", port=" + port +
                ", timeoutMillis=" + timeoutMillis +
                '}';
    }
}
