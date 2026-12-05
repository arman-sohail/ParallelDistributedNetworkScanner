
package com.networkscanner.parallel;

import com.networkscanner.model.ScanResult;
import com.networkscanner.model.ScanTask;
import com.networkscanner.scanner.PortScanner;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelScanner {

    private long executionTimeNanos;

    public List<ScanResult> scanTasks(
            List<ScanTask> tasks,
            int threadCount) {

        if (tasks == null || tasks.isEmpty()) {
            throw new IllegalArgumentException(
                    "Scanning task list cannot be empty.");
        }

        if (threadCount < 1 || threadCount > 256) {
            throw new IllegalArgumentException(
                    "Thread count must be between 1 and 256.");
        }

        List<ScanResult> results = new ArrayList<>();

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        long startTime = System.nanoTime();

        try {

            List<Callable<ScanResult>> scanJobs = new ArrayList<>();

            for (ScanTask task : tasks) {

                Callable<ScanResult> job = () ->
                        PortScanner.scanPort(
                                task.getTargetHost(),
                                task.getPort(),
                                task.getTimeoutMillis()
                        );

                scanJobs.add(job);
            }

            List<Future<ScanResult>> futures =
                    executor.invokeAll(scanJobs);

            for (Future<ScanResult> future : futures) {
                results.add(future.get());
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Parallel scanning was interrupted.", e);

        } catch (ExecutionException e) {

            throw new IllegalStateException(
                    "A parallel scanning task failed.", e);

        } finally {

            executor.shutdown();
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
