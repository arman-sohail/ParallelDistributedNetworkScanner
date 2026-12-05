
package com.networkscanner.benchmark;

import com.networkscanner.distributed.DistributedMaster;
import com.networkscanner.model.BenchmarkResult;
import com.networkscanner.model.ScanResult;
import com.networkscanner.model.ScanTask;
import com.networkscanner.parallel.ParallelScanner;
import com.networkscanner.sequential.SequentialScanner;

import java.util.ArrayList;
import java.util.List;

public class BenchmarkRunner {

    private final List<BenchmarkResult> benchmarkResults =
            new ArrayList<>();

    public List<BenchmarkResult> runBenchmark(
            List<ScanTask> tasks,
            int threadCount,
            int workerCount) {

        if (tasks == null || tasks.isEmpty()) {
            throw new IllegalArgumentException(
                    "Benchmark task list cannot be empty.");
        }

        if (threadCount < 1 || threadCount > 256) {
            throw new IllegalArgumentException(
                    "Thread count must be between 1 and 256.");
        }

        if (workerCount < 1 || workerCount > 16) {
            throw new IllegalArgumentException(
                    "Worker count must be between 1 and 16.");
        }

        benchmarkResults.clear();

        System.out.println("\nStarting benchmark...");
        System.out.println("Total tasks: " + tasks.size());

        // Warm-up run: Sequential
        System.out.println("\nRunning sequential warm-up...");
        new SequentialScanner().scanTasks(tasks);

        // Warm-up run: Parallel
        System.out.println("Running parallel warm-up...");
        new ParallelScanner().scanTasks(tasks, threadCount);

        // Warm-up run: Distributed
        System.out.println("Running distributed warm-up...");
        runDistributedWarmup(tasks, workerCount);

        System.out.println("\nWarm-up completed.");
        System.out.println("Starting measured benchmark runs...\n");

        // Measured Sequential Run
        SequentialScanner sequentialScanner =
                new SequentialScanner();

        List<ScanResult> sequentialResults =
                sequentialScanner.scanTasks(tasks);

        long sequentialTime =
                sequentialScanner.getExecutionTimeNanos();

        int sequentialOpen = countOpenPorts(sequentialResults);
        int sequentialClosed = countClosedPorts(sequentialResults);

        benchmarkResults.add(
                new BenchmarkResult(
                        "Sequential",
                        sequentialTime,
                        tasks.size(),
                        sequentialOpen,
                        sequentialClosed,
                        1,
                        1.0,
                        100.0
                )
        );

        System.out.println("Sequential benchmark completed.");

        // Measured Parallel Run
        ParallelScanner parallelScanner =
                new ParallelScanner();

        List<ScanResult> parallelResults =
                parallelScanner.scanTasks(tasks, threadCount);

        long parallelTime =
                parallelScanner.getExecutionTimeNanos();

        int parallelOpen = countOpenPorts(parallelResults);
        int parallelClosed = countClosedPorts(parallelResults);

        double parallelSpeedup =
                calculateSpeedup(sequentialTime, parallelTime);

        double parallelEfficiency =
                calculateEfficiency(parallelSpeedup, threadCount);

        benchmarkResults.add(
                new BenchmarkResult(
                        "Parallel",
                        parallelTime,
                        tasks.size(),
                        parallelOpen,
                        parallelClosed,
                        threadCount,
                        parallelSpeedup,
                        parallelEfficiency
                )
        );

        System.out.println("Parallel benchmark completed.");

        // Measured Distributed Run
        DistributedMaster distributedMaster =
                new DistributedMaster();

        try {

            distributedMaster.startWorkers(workerCount);

            List<String> distributedResults =
                    distributedMaster.distributeTasks(tasks);

            long distributedTime =
                    distributedMaster.getExecutionTimeNanos();

            int distributedOpen =
                    countDistributedStatus(distributedResults, "OPEN");

            int distributedClosed =
                    countDistributedStatus(distributedResults, "CLOSED");

            double distributedSpeedup =
                    calculateSpeedup(sequentialTime, distributedTime);

            double distributedEfficiency =
                    calculateEfficiency(
                            distributedSpeedup,
                            workerCount
                    );

            benchmarkResults.add(
                    new BenchmarkResult(
                            "Distributed",
                            distributedTime,
                            distributedResults.size(),
                            distributedOpen,
                            distributedClosed,
                            workerCount,
                            distributedSpeedup,
                            distributedEfficiency
                    )
            );

            System.out.println("Distributed benchmark completed.");

            System.out.println("\nWorker Workloads:");

            for (String workload :
                    distributedMaster.getWorkerWorkloads()) {

                System.out.println(workload);
            }

        } finally {

            distributedMaster.shutdownWorkers();
        }

        displayResults();

        return new ArrayList<>(benchmarkResults);
    }

    private void runDistributedWarmup(
            List<ScanTask> tasks,
            int workerCount) {

        DistributedMaster warmupMaster =
                new DistributedMaster();

        try {

            warmupMaster.startWorkers(workerCount);
            warmupMaster.distributeTasks(tasks);

        } finally {

            warmupMaster.shutdownWorkers();
        }
    }

    private int countOpenPorts(List<ScanResult> results) {

        int count = 0;

        for (ScanResult result : results) {
            if (result.isOpen()) {
                count++;
            }
        }

        return count;
    }

    private int countClosedPorts(List<ScanResult> results) {

        int count = 0;

        for (ScanResult result : results) {
            if (result.getStatus().name().equals("CLOSED")) {
                count++;
            }
        }

        return count;
    }

    private int countDistributedStatus(
            List<String> results,
            String status) {

        int count = 0;

        for (String result : results) {

            String[] values = result.split("\\|");

            if (values.length >= 3
                    && values[2].equalsIgnoreCase(status)) {
                count++;
            }
        }

        return count;
    }

    private double calculateSpeedup(
            long sequentialTime,
            long parallelTime) {

        if (parallelTime <= 0) {
            return 0.0;
        }

        return (double) sequentialTime / parallelTime;
    }

    private double calculateEfficiency(
            double speedup,
            int processingUnits) {

        if (processingUnits <= 0) {
            return 0.0;
        }

        return (speedup / processingUnits) * 100.0;
    }

    public void displayResults() {

        System.out.println("\n========== BENCHMARK RESULTS ==========");

        System.out.printf(
                "%-15s | %12s | %5s | %5s | %5s | %8s | %10s%n",
                "Mode",
                "Time (ms)",
                "Tasks",
                "Open",
                "Closed",
                "Speedup",
                "Efficiency"
        );

        System.out.println(
                "--------------------------------------------------------------------------"
        );

        for (BenchmarkResult result : benchmarkResults) {
            System.out.println(result);
        }

        System.out.println(
                "========================================"
        );
    }

    public List<BenchmarkResult> getBenchmarkResults() {
        return new ArrayList<>(benchmarkResults);
    }
}
