
package com.networkscanner.model;

public class WorkerInfo {

    private String workerId;
    private String host;
    private int port;
    private boolean active;

    public WorkerInfo(String workerId, String host, int port) {
        this.workerId = workerId;
        this.host = host;
        this.port = port;
        this.active = false;
    }

    public String getWorkerId() {
        return workerId;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "WorkerInfo{" +
                "workerId='" + workerId + '\'' +
                ", host='" + host + '\'' +
                ", port=" + port +
                ", active=" + active +
                '}';
    }
}
