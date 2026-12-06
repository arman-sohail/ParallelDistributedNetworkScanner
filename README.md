
# Parallel and Distributed Network Scanner

A Java-based network scanning application developed to explore and compare sequential, parallel, and distributed TCP port scanning techniques.

The project demonstrates how network scanning performance can be improved through multithreading and multiple worker processes running independently on the same or different computing environments.

## Project Information

| Item | Details |
|---|---|
| Project Name | Parallel and Distributed Network Scanner |
| Programming Language | Java |
| Java Version | 21 |
| Build Tool | Apache Maven |
| IDE | Visual Studio Code |
| Testing Framework | JUnit 5 |
| Chart Library | JFreeChart |
| Build System | Maven |

## Features

### 1. Network Discovery
- Accepts IPv4 CIDR network ranges.
- Identifies reachable hosts.
- Validates network addresses and timeouts.
- Supports networks containing up to 256 addresses per discovery request.

### 2. Sequential TCP Port Scanning
- Scans ports one at a time.
- Uses Java Socket connections.
- Records port status and scanning duration.
- Identifies common services through port-number mapping.

### 3. Parallel TCP Port Scanning
- Uses Java ExecutorService.
- Executes scanning tasks concurrently.
- Uses Callable and Future for task execution and result collection.
- Supports configurable thread counts.

### 4. Distributed TCP Port Scanning
- Uses a master-worker architecture.
- Starts independent worker JVM processes.
- Communicates through Java ServerSocket and Socket.
- Distributes scanning tasks among available workers.
- Collects results from workers.
- Includes worker availability checks and task reassignment.

### 5. Performance Benchmarking
- Compares sequential, parallel, and distributed scanning.
- Uses System.nanoTime() for execution-time measurement.
- Calculates speedup and parallel efficiency.
- Displays worker workload information.
- Performs warm-up executions before measured benchmarks.

### 6. Performance Visualization
Generates performance charts using JFreeChart:

- Execution Time Comparison
- Speedup Comparison
- Efficiency Comparison

### 7. Report Export
Supports exporting scan results into:

- CSV format
- JSON format

### 8. Automated Testing
Uses JUnit 5 to test:

- Input validation
- Network discovery
- TCP port scanning
- Sequential scanning
- Parallel scanning
- Distributed worker communication
- Distributed master operations
- Worker failover
- Benchmark calculations
- Performance chart generation
- CSV and JSON report exports
- Data models and network utilities

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Core application development |
| Maven | Dependency management and build automation |
| ExecutorService | Multithreaded task execution |
| Callable and Future | Concurrent task processing |
| Socket and ServerSocket | TCP communication |
| ProcessBuilder | Starting independent worker processes |
| JUnit 5 | Automated testing |
| JFreeChart | Performance visualization |
| CSV and JSON | Scan report formats |
| Git and GitHub | Version control and project hosting |

## Project Structure

```text
ParallelDistributedNetworkScanner/
├── src/
│   ├── main/
│   │   ├── java/com/networkscanner/
│   │   │   ├── benchmark/
│   │   │   ├── distributed/
│   │   │   ├── export/
│   │   │   ├── model/
│   │   │   ├── parallel/
│   │   │   ├── scanner/
│   │   │   ├── sequential/
│   │   │   ├── utils/
│   │   │   └── visualization/
│   │   └── resources/
│   └── test/
│       └── java/com/networkscanner/
├── docs/
├── input/
├── output/
├── presentation/
├── screenshots/
├── pom.xml
├── README.md
└── .gitignore
