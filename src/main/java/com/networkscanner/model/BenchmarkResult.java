
package com.networkscanner.model;

public class BenchmarkResult {

    private String mode;
    private long executionTimeNanos;
    private int tasksCompleted;
    private int workerCount;

    public BenchmarkResult(String mode, long executionTimeNanos,
                           int tasksCompleted, int workerCount) {

        this.mode = mode;
        this.executionTimeNanos = executionTimeNanos;
        this.tasksCompleted = tasksCompleted;
        this.workerCount = workerCount;
    }

    public String getMode() {
        return mode;
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    public int getTasksCompleted() {
        return tasksCompleted;
    }

    public int getWorkerCount() {
        return workerCount;
    }

    public double getExecutionTimeMillis() {
        return executionTimeNanos / 1_000_000.0;
    }

    public double getExecutionTimeSeconds() {
        return executionTimeNanos / 1_000_000_000.0;
    }

    @Override
    public String toString() {
        return "BenchmarkResult{" +
                "mode='" + mode + '\'' +
                ", executionTimeMillis=" + getExecutionTimeMillis() +
                ", tasksCompleted=" + tasksCompleted +
                ", workerCount=" + workerCount +
                '}';
    }
}
