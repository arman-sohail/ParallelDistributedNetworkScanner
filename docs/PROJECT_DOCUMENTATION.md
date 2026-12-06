
# Parallel and Distributed Network Scanner
## Technical Project Documentation

## 1. Introduction

The Parallel and Distributed Network Scanner is a Java-based application developed to scan TCP ports and compare three processing approaches: sequential, parallel, and distributed scanning.

The project demonstrates network discovery, TCP communication, concurrent task execution, independent worker processes, performance measurement, report generation, and performance visualization.

## 2. Objectives

- Implement sequential TCP port scanning.
- Implement multithreaded TCP port scanning.
- Develop a distributed master-worker scanning architecture.
- Measure execution time and compare scanning approaches.
- Calculate speedup and parallel efficiency.
- Implement worker availability handling and task reassignment.
- Export scan results in CSV and JSON formats.
- Generate performance charts.
- Validate application functionality through automated tests.

## 3. System Requirements

| Component | Requirement |
|---|---|
| Operating System | Windows 11 |
| Programming Language | Java 21 |
| Build Tool | Apache Maven |
| Testing Framework | JUnit 5 |
| Visualization | JFreeChart |
| IDE | Visual Studio Code |
| Network Protocol | TCP |

## 4. System Architecture

The application uses a modular architecture.

### 4.1 Main Application

The Main class provides the console menu and coordinates the application's modules.

### 4.2 Network Discovery

NetworkDiscovery accepts IPv4 CIDR ranges and attempts to identify reachable hosts using Java InetAddress functionality.

### 4.3 TCP Port Scanner

PortScanner performs TCP connection attempts using Java Socket. It records the result, connection duration, and associated service name.

The scanner classifies results as:

- OPEN
- CLOSED
- FILTERED
- ERROR

ServiceDetector associates common port numbers with commonly used service names. This is port-based identification, not banner verification.

### 4.4 Sequential Scanning

SequentialScanner processes scanning tasks one at a time.

Each task is passed to PortScanner, and its result is collected before the next task is processed.

### 4.5 Parallel Scanning

ParallelScanner uses Java ExecutorService to execute multiple scanning tasks concurrently.

Callable represents individual scanning tasks, while Future is used to retrieve their results.

The number of worker threads can be configured.

### 4.6 Distributed Scanning

The distributed module follows a master-worker architecture.

**Master responsibilities:**

- Start independent worker JVM processes.
- Assign scanning tasks to workers.
- Communicate through TCP sockets.
- Collect worker responses.
- Track worker availability and workload.
- Reassign tasks when a worker becomes unavailable.
- Shut down worker processes.

**Worker responsibilities:**

- Accept a connection from the master.
- Receive scanning tasks.
- Execute TCP port scans.
- Return scan results.
- Process shutdown commands.

Worker processes are started using Java ProcessBuilder. Communication uses ServerSocket and Socket.

The current implementation runs worker JVM processes locally on the same computer.

## 5. Scanning Workflow

1. The user selects a scanning mode.
2. The application validates the target address and port range.
3. ScanTask objects are created.
4. The selected scanning module processes the tasks.
5. PortScanner attempts TCP connections.
6. ScanResult objects store the results.
7. Results are displayed or exported.
8. Benchmarking compares the scanning modes when requested.

## 6. Performance Benchmarking

BenchmarkRunner compares sequential, parallel, and distributed execution.

System.nanoTime() is used for elapsed-time measurement.

### 6.1 Execution Time

Execution time represents the elapsed time required to complete a scanning workload.

### 6.2 Speedup

Speedup is calculated as:

Speedup = Sequential Execution Time / Parallel or Distributed Execution Time

### 6.3 Efficiency

Parallel efficiency is calculated as:

Efficiency = Speedup / Number of Processing Workers × 100

For parallel scanning, the worker count represents the configured thread count. For distributed scanning, it represents the configured worker-process count.

Small workloads and system scheduling can produce unstable measurements or efficiency values above 100%.

### 6.4 Warm-up

The benchmark performs warm-up executions before measured runs to reduce some JVM startup and runtime effects.

## 7. Performance Visualization

PerformanceChart uses JFreeChart to generate three PNG charts:

- execution_time_chart.png
- speedup_chart.png
- efficiency_chart.png

The charts are saved in the output directory.

## 8. Report Generation

The application supports two report formats.

### CSV Export

CsvReportExporter writes scan results with the following fields:

- Host
- Port
- Status
- Service
- Duration_Nanos
- Duration_Millis

### JSON Export

JsonReportExporter writes structured scan result objects containing:

- host
- port
- status
- serviceName
- durationNanos
- durationMillis

Both exporters support UTF-8 output and create parent directories when necessary.

## 9. Automated Testing

The project uses JUnit 5.

The current test suite contains 89 tests covering:

- Input validation
- Network utilities
- Network discovery
- Port scanning
- Service detection
- Sequential scanning
- Parallel scanning
- Distributed worker communication
- Distributed master operations
- Worker failover
- Benchmarking
- Performance chart generation
- CSV report export
- JSON report export
- Data models

Latest recorded test result:

| Test Metric | Result |
|---|---:|
| Tests | 89 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build | SUCCESS |

## 10. Project Directory Structure

```text
ParallelDistributedNetworkScanner/
├── src/
│   ├── main/java/com/networkscanner/
│   │   ├── benchmark/
│   │   ├── distributed/
│   │   ├── export/
│   │   ├── model/
│   │   ├── parallel/
│   │   ├── scanner/
│   │   ├── sequential/
│   │   ├── utils/
│   │   └── visualization/
│   └── test/java/com/networkscanner/
├── docs/
├── input/
├── output/
├── presentation/
├── screenshots/
├── pom.xml
├── README.md
└── .gitignore
```

## 11. Build and Execution

Compile the application:

```powershell
mvn clean compile
```

Run automated tests:

```powershell
mvn clean test
```

Start the application:

```powershell
mvn exec:java "-Dexec.mainClass=com.networkscanner.scanner.Main"
```

## 12. Limitations

- Network discovery depends on host reachability and firewall configuration.
- TCP connection results depend on network conditions and timeout settings.
- Service names are inferred from port numbers rather than verified through service banners.
- Distributed workers currently run as local JVM processes.
- Worker startup and communication overhead can make distributed scanning slower for small workloads.
- Benchmark results vary with system load and network conditions.
- The application does not implement GPU acceleration.

## 13. Security Considerations

The application is intended for authorized network testing and educational experiments.

Users should only scan systems and networks for which they have permission. Scanning limits and connection timeouts should be configured responsibly.

## 14. Conclusion

The project demonstrates the implementation and comparison of sequential, parallel, and distributed TCP scanning using Java 21.

It combines concurrent programming, process management, socket communication, benchmarking, automated testing, data export, and visualization in one modular application.
"@ | Set-Content docs/PROJECT_DOCUMENTATION.md -Encoding utf8
