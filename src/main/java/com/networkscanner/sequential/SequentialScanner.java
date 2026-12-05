
package com.networkscanner.sequential;

import com.networkscanner.model.ScanResult;
import com.networkscanner.model.ScanTask;
import com.networkscanner.scanner.PortScanner;

import java.util.ArrayList;
import java.util.List;

public class SequentialScanner {

    private long executionTimeNanos;

    public List<ScanResult> scanTasks(List<ScanTask> tasks) {

        if (tasks == null || tasks.isEmpty()) {
            throw new IllegalArgumentException(
                    "Scanning task list cannot be empty.");
        }

        List<ScanResult> results = new ArrayList<>();

        long startTime = System.nanoTime();

        for (ScanTask task : tasks) {

            ScanResult result = PortScanner.scanPort(
                    task.getTargetHost(),
                    task.getPort(),
                    task.getTimeoutMillis()
            );

            results.add(result);
        }

        executionTimeNanos = System.nanoTime() - startTime;

        return results;
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    public double getExecutionTimeMillis() {
        return executionTimeNanos / 1_000_000.0;
    }
}
