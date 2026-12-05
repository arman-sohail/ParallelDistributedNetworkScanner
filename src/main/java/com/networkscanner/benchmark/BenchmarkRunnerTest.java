
package com.networkscanner.benchmark;

import com.networkscanner.model.BenchmarkResult;
import com.networkscanner.model.ScanTask;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.List;

public class BenchmarkRunnerTest {

    public static void main(String[] args) {

        System.out.println("========== BENCHMARK TEST ==========");

        List<ServerSocket> openServers = new ArrayList<>();
        List<ScanTask> tasks = new ArrayList<>();

        try {

            for (int i = 0; i < 2; i++) {
                openServers.add(new ServerSocket(0));
            }

            List<Integer> closedPorts = new ArrayList<>();

            for (int i = 0; i < 2; i++) {
                try (ServerSocket temporaryServer = new ServerSocket(0)) {
                    closedPorts.add(temporaryServer.getLocalPort());
                }
            }

            tasks.add(new ScanTask(
                    "127.0.0.1",
                    openServers.get(0).getLocalPort(),
                    2000
            ));

            tasks.add(new ScanTask(
                    "127.0.0.1",
                    closedPorts.get(0),
                    2000
            ));

            tasks.add(new ScanTask(
                    "127.0.0.1",
                    openServers.get(1).getLocalPort(),
                    2000
            ));

            tasks.add(new ScanTask(
                    "127.0.0.1",
                    closedPorts.get(1),
                    2000
            ));

            BenchmarkRunner runner = new BenchmarkRunner();

            List<BenchmarkResult> results =
                    runner.runBenchmark(tasks, 4, 2);

            if (results.size() != 3) {
                throw new AssertionError(
                        "Expected three benchmark results.");
            }

            for (BenchmarkResult result : results) {

                if (result.getTotalTasks() != 4) {
                    throw new AssertionError(
                            "Incorrect task count for "
                            + result.getScanMode());
                }

                if (result.getOpenPorts() != 2
                        || result.getClosedPorts() != 2) {
                    throw new AssertionError(
                            "Incorrect port counts for "
                            + result.getScanMode());
                }

                if (result.getExecutionTimeNanos() <= 0) {
                    throw new AssertionError(
                            "Invalid execution time for "
                            + result.getScanMode());
                }

                if (result.getSpeedup() <= 0
                        || result.getEfficiency() <= 0) {
                    throw new AssertionError(
                            "Invalid benchmark calculations for "
                            + result.getScanMode());
                }
            }

            System.out.println(
                    "\nAll benchmark tests passed successfully."
            );

        } catch (Exception e) {

            System.out.println("\nBenchmark test failed.");
            e.printStackTrace();

        } finally {

            for (ServerSocket server : openServers) {
                try {
                    server.close();
                } catch (IOException e) {
                    System.out.println(
                            "Error closing test server.");
                }
            }
        }

        System.out.println("\n===================================");
    }
}
