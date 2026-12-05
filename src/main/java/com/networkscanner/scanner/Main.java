
package com.networkscanner.scanner;

import com.networkscanner.benchmark.BenchmarkRunner;
import com.networkscanner.distributed.DistributedMaster;
import com.networkscanner.export.CsvReportExporter;
import com.networkscanner.export.JsonReportExporter;
import com.networkscanner.model.BenchmarkResult;
import com.networkscanner.model.ScanResult;
import com.networkscanner.model.ScanTask;
import com.networkscanner.model.ScanStatus;
import com.networkscanner.parallel.ParallelScanner;
import com.networkscanner.sequential.SequentialScanner;
import com.networkscanner.utils.InputValidator;
import com.networkscanner.visualization.PerformanceChart;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner input = new Scanner(System.in);

    private static final List<ScanResult> scanResults =
            new ArrayList<>();

    private static List<BenchmarkResult> benchmarkResults =
            new ArrayList<>();

    public static void main(String[] args) {

        System.out.println("=================================================");
        System.out.println("       PARALLEL AND DISTRIBUTED NETWORK SCANNER");
        System.out.println("=================================================");
        System.out.println("Java Version: 21");
        System.out.println("Project Version: 1.0");
        System.out.println("=================================================");

        boolean running = true;

        while (running) {

            displayMenu();

            System.out.print("Enter your choice: ");

            String choice = input.nextLine().trim();

            try {

                switch (choice) {

                    case "1":
                        networkDiscovery();
                        break;

                    case "2":
                        sequentialScanning();
                        break;

                    case "3":
                        parallelScanning();
                        break;

                    case "4":
                        distributedScanning();
                        break;

                    case "5":
                        comparePerformance();
                        break;

                    case "6":
                        viewScanResults();
                        break;

                    case "7":
                        exportScanReport();
                        break;

                    case "8":
                        viewPerformanceGraphs();
                        break;

                    case "9":
                        running = false;
                        System.out.println(
                                "Exiting Network Scanner. Goodbye!");
                        break;

                    default:
                        System.out.println(
                                "Invalid choice. Enter a number from 1 to 9.");
                }

            } catch (Exception e) {

                System.out.println(
                        "Operation failed: " + e.getMessage());
            }

            System.out.println();
        }

        input.close();
    }

    private static void displayMenu() {

        System.out.println();
        System.out.println("==================== MAIN MENU ==================");
        System.out.println("1. Network Discovery");
        System.out.println("2. Sequential Port Scanning");
        System.out.println("3. Parallel Port Scanning");
        System.out.println("4. Distributed Port Scanning");
        System.out.println("5. Compare Performance");
        System.out.println("6. View Scan Results");
        System.out.println("7. Export Scan Report");
        System.out.println("8. View Performance Graphs");
        System.out.println("9. Exit");
        System.out.println("=================================================");
    }

    private static void networkDiscovery() throws IOException {

        System.out.print(
                "Enter authorized IPv4 network in CIDR format: ");

        String cidr = input.nextLine().trim();

        System.out.print("Enter timeout in milliseconds: ");

        int timeout = readInteger();

        if (!InputValidator.isValidTimeout(timeout)) {
            System.out.println(
                    "Invalid timeout. Use 1 to 120000 ms.");
            return;
        }

        List<String> hosts =
                NetworkDiscovery.discoverHosts(cidr, timeout);

        System.out.println("\nDiscovered Hosts:");

        if (hosts.isEmpty()) {

            System.out.println("No reachable hosts found.");

        } else {

            for (String host : hosts) {
                System.out.println(host);
            }
        }
    }

    private static void sequentialScanning() {

        List<ScanTask> tasks = createScanTasks();

        if (tasks == null) {
            return;
        }

        SequentialScanner scanner = new SequentialScanner();

        List<ScanResult> results = scanner.scanTasks(tasks);

        scanResults.addAll(results);

        displayScanResults(results);

        System.out.printf(
                "Sequential execution time: %.3f ms%n",
                scanner.getExecutionTimeMillis()
        );
    }

    private static void parallelScanning() {

        List<ScanTask> tasks = createScanTasks();

        if (tasks == null) {
            return;
        }

        System.out.print("Enter thread count (1-256): ");

        int threadCount = readInteger();

        if (!InputValidator.isValidThreadCount(threadCount)) {
            System.out.println("Invalid thread count.");
            return;
        }

        ParallelScanner scanner = new ParallelScanner();

        List<ScanResult> results =
                scanner.scanTasks(tasks, threadCount);

        scanResults.addAll(results);

        displayScanResults(results);

        System.out.printf(
                "Parallel execution time: %.3f ms%n",
                scanner.getExecutionTimeMillis()
        );
    }

    private static void distributedScanning() {

        List<ScanTask> tasks = createScanTasks();

        if (tasks == null) {
            return;
        }

        System.out.print("Enter worker count (1-16): ");

        int workerCount = readInteger();

        if (workerCount < 1 || workerCount > 16) {
            System.out.println("Invalid worker count.");
            return;
        }

        DistributedMaster master = new DistributedMaster();

        try {

            master.startWorkers(workerCount);

            List<String> results = master.distributeTasks(tasks);

            System.out.println("\nDistributed Scan Results:");

            for (String result : results) {

                String[] values = result.split("\\|", -1);

                if (values.length != 5) {
                    throw new IllegalStateException(
                            "Invalid response received from distributed worker: "
                                    + result
                    );
                }

                ScanResult scanResult = new ScanResult(
                        values[0],
                        Integer.parseInt(values[1]),
                        ScanStatus.valueOf(values[2]),
                        Long.parseLong(values[3]),
                        values[4]
                );

                scanResults.add(scanResult);

                System.out.println(scanResult);
            }

            System.out.printf(
                    "Distributed execution time: %.3f ms%n",
                    master.getExecutionTimeMillis()
            );

            System.out.println("\nWorker Workloads:");

            for (String workload : master.getWorkerWorkloads()) {
                System.out.println(workload);
            }

        } finally {

            master.shutdownWorkers();
        }
    }

    private static void comparePerformance() {

        List<ScanTask> tasks = createScanTasks();

        if (tasks == null) {
            return;
        }

        System.out.print("Enter thread count (1-256): ");

        int threadCount = readInteger();

        if (!InputValidator.isValidThreadCount(threadCount)) {
            System.out.println("Invalid thread count.");
            return;
        }

        System.out.print("Enter worker count (1-16): ");

        int workerCount = readInteger();

        if (workerCount < 1 || workerCount > 16) {
            System.out.println("Invalid worker count.");
            return;
        }

        BenchmarkRunner runner = new BenchmarkRunner();

        benchmarkResults = runner.runBenchmark(
                tasks,
                threadCount,
                workerCount
        );

        System.out.println(
                "Performance comparison completed.");
    }

    private static void viewScanResults() {

        if (scanResults.isEmpty()) {
            System.out.println("No scan results available.");
            return;
        }

        System.out.println(
                "\n========== ALL SCAN RESULTS ==========");

        displayScanResults(scanResults);
    }

    private static void exportScanReport() throws IOException {

        if (scanResults.isEmpty()) {
            System.out.println(
                    "No scan results available to export.");
            return;
        }

        System.out.println("\nChoose Report Format:");
        System.out.println("1. CSV");
        System.out.println("2. JSON");

        System.out.print("Enter choice: ");

        String choice = input.nextLine().trim();

        if (!choice.equals("1") && !choice.equals("2")) {
            System.out.println("Invalid report format.");
            return;
        }

        System.out.print("Enter output file path: ");

        String filePath = input.nextLine().trim();

        if (filePath.isEmpty()) {
            System.out.println("File path cannot be empty.");
            return;
        }

        Path path = Path.of(filePath);

        if (choice.equals("1")) {

            new CsvReportExporter().export(
                    scanResults,
                    path
            );

            System.out.println(
                    "CSV report exported: " + path);

        } else {

            new JsonReportExporter().export(
                    scanResults,
                    path
            );

            System.out.println(
                    "JSON report exported: " + path);
        }
    }

    private static void viewPerformanceGraphs() throws IOException {

        if (benchmarkResults.isEmpty()) {
            System.out.println(
                    "No benchmark results available. Run option 5 first.");
            return;
        }

        PerformanceChart chart = new PerformanceChart();

        chart.generateExecutionTimeChart(benchmarkResults);
        chart.generateSpeedupChart(benchmarkResults);
        chart.generateEfficiencyChart(benchmarkResults);

        System.out.println(
                "All performance graphs generated in output folder.");
    }

    private static List<ScanTask> createScanTasks() {

        List<ScanTask> tasks = new ArrayList<>();

        System.out.print("Enter target IPv4 address: ");

        String host = input.nextLine().trim();

        if (!InputValidator.isValidIPv4(host)) {
            System.out.println("Invalid IPv4 address.");
            return null;
        }

        System.out.print("Enter starting port (1-65535): ");

        int startPort = readInteger();

        System.out.print("Enter ending port (1-65535): ");

        int endPort = readInteger();

        if (!InputValidator.isValidPort(startPort)
                || !InputValidator.isValidPort(endPort)
                || endPort < startPort) {

            System.out.println("Invalid port range.");
            return null;
        }

        if ((long) endPort - startPort + 1 > 1024) {
            System.out.println(
                    "Maximum 1024 ports are allowed per scan.");
            return null;
        }

        System.out.print("Enter timeout in milliseconds: ");

        int timeout = readInteger();

        if (!InputValidator.isValidTimeout(timeout)) {
            System.out.println("Invalid timeout.");
            return null;
        }

        for (int port = startPort; port <= endPort; port++) {
            tasks.add(new ScanTask(host, port, timeout));
        }

        return tasks;
    }

    private static int readInteger() {

        String value = input.nextLine().trim();

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void displayScanResults(
            List<ScanResult> results) {

        System.out.println("\n========== SCAN RESULTS ==========");

        for (ScanResult result : results) {
            System.out.println(result);
        }

        System.out.println(
                "Total Results: " + results.size());
    }
}
