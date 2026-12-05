
package com.networkscanner.model;

public class BenchmarkResult {

    private final String scanMode;
    private final long executionTimeNanos;
    private final int totalTasks;
    private final int openPorts;
    private final int closedPorts;
    private final int workerCount;
    private final double speedup;
    private final double efficiency;

    public BenchmarkResult(
            String scanMode,
            long executionTimeNanos,
            int totalTasks,
            int openPorts,
            int closedPorts,
            int workerCount,
            double speedup,
            double efficiency) {

        this.scanMode = scanMode;
        this.executionTimeNanos = executionTimeNanos;
        this.totalTasks = totalTasks;
        this.openPorts = openPorts;
        this.closedPorts = closedPorts;
        this.workerCount = workerCount;
        this.speedup = speedup;
        this.efficiency = efficiency;
    }

    public BenchmarkResult(
            String mode,
            long executionTimeNanos,
            int tasksCompleted,
            int workerCount) {

        this(mode, executionTimeNanos, tasksCompleted,
                0, 0, workerCount, 1.0, 100.0);
    }

    public String getScanMode() {
        return scanMode;
    }

    public String getMode() {
        return scanMode;
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    public double getExecutionTimeMillis() {
        return executionTimeNanos / 1_000_000.0;
    }

    public double getExecutionTimeSeconds() {
        return executionTimeNanos / 1_000_000_000.0;
    }

    public int getTotalTasks() {
        return totalTasks;
    }

    public int getTasksCompleted() {
        return totalTasks;
    }

    public int getOpenPorts() {
        return openPorts;
    }

    public int getClosedPorts() {
        return closedPorts;
    }

    public int getWorkerCount() {
        return workerCount;
    }

    public double getSpeedup() {
        return speedup;
    }

    public double getEfficiency() {
        return efficiency;
    }

    @Override
    public String toString() {
        return String.format(
                "%-15s | %10.3f ms | %5d | %5d | %5d | %8.2f | %8.2f%%",
                scanMode,
                getExecutionTimeMillis(),
                totalTasks,
                openPorts,
                closedPorts,
                speedup,
                efficiency
        );
    }
}
