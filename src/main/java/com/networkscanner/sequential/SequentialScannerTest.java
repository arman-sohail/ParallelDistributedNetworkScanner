
package com.networkscanner.sequential;

import com.networkscanner.model.ScanResult;
import com.networkscanner.model.ScanStatus;
import com.networkscanner.model.ScanTask;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.List;

public class SequentialScannerTest {

    public static void main(String[] args) {

        System.out.println("========== SEQUENTIAL SCANNER TEST ==========");

        try (ServerSocket openServer = new ServerSocket(0)) {

            int openPort = openServer.getLocalPort();

            int closedPort;

            try (ServerSocket temporaryServer = new ServerSocket(0)) {
                closedPort = temporaryServer.getLocalPort();
            }

            List<ScanTask> tasks = new ArrayList<>();

            tasks.add(new ScanTask("127.0.0.1", openPort, 2000));
            tasks.add(new ScanTask("127.0.0.1", closedPort, 2000));

            SequentialScanner scanner = new SequentialScanner();

            List<ScanResult> results = scanner.scanTasks(tasks);

            System.out.println("\nScanning Results:");

            for (ScanResult result : results) {
                System.out.println(result);
            }

            System.out.println("\nTotal Tasks: " + results.size());

            System.out.println(
                    "Total Execution Time: "
                    + scanner.getExecutionTimeMillis()
                    + " ms"
            );

            long openCount = results.stream()
                    .filter(result -> result.getStatus() == ScanStatus.OPEN)
                    .count();

            long closedCount = results.stream()
                    .filter(result -> result.getStatus() == ScanStatus.CLOSED)
                    .count();

            System.out.println("Open Ports: " + openCount);
            System.out.println("Closed Ports: " + closedCount);

            if (openCount == 1 && closedCount == 1) {
                System.out.println("\nSequential scanner test passed.");
            } else {
                System.out.println("\nSequential scanner test failed.");
            }

        } catch (IOException e) {

            System.out.println("Test error: " + e.getMessage());
        }

        System.out.println("\n=============================================");
    }
}
