
package com.networkscanner.parallel;

import com.networkscanner.model.ScanResult;
import com.networkscanner.model.ScanStatus;
import com.networkscanner.model.ScanTask;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.List;

public class ParallelScannerTest {

    public static void main(String[] args) {

        System.out.println("========== PARALLEL SCANNER TEST ==========");

        try (ServerSocket openServer1 = new ServerSocket(0);
             ServerSocket openServer2 = new ServerSocket(0)) {

            int openPort1 = openServer1.getLocalPort();
            int openPort2 = openServer2.getLocalPort();

            int closedPort1;
            int closedPort2;

            try (ServerSocket temporaryServer1 = new ServerSocket(0);
                 ServerSocket temporaryServer2 = new ServerSocket(0)) {

                closedPort1 = temporaryServer1.getLocalPort();
                closedPort2 = temporaryServer2.getLocalPort();
            }

            List<ScanTask> tasks = new ArrayList<>();

            tasks.add(new ScanTask("127.0.0.1", openPort1, 2000));
            tasks.add(new ScanTask("127.0.0.1", closedPort1, 2000));
            tasks.add(new ScanTask("127.0.0.1", openPort2, 2000));
            tasks.add(new ScanTask("127.0.0.1", closedPort2, 2000));

            int threadCount = 4;

            ParallelScanner scanner = new ParallelScanner();

            List<ScanResult> results =
                    scanner.scanTasks(tasks, threadCount);

            System.out.println("\nScanning Results:");

            for (ScanResult result : results) {
                System.out.println(result);
            }

            long openCount = results.stream()
                    .filter(result -> result.getStatus() == ScanStatus.OPEN)
                    .count();

            long closedCount = results.stream()
                    .filter(result -> result.getStatus() == ScanStatus.CLOSED)
                    .count();

            System.out.println("\nTotal Tasks: " + results.size());
            System.out.println("Thread Count: " + threadCount);

            System.out.println(
                    "Total Execution Time: "
                    + scanner.getExecutionTimeMillis()
                    + " ms"
            );

            System.out.println("Open Ports: " + openCount);
            System.out.println("Closed Ports: " + closedCount);

            if (openCount == 2 && closedCount == 2) {
                System.out.println("\nParallel scanner test passed.");
            } else {
                System.out.println("\nParallel scanner test failed.");
            }

        } catch (IOException e) {

            System.out.println("Test error: " + e.getMessage());
        }

        System.out.println("\n===========================================");
    }
}
