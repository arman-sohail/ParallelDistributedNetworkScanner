# Parallel and Distributed Network Scanner
A Java 21 console application developed to implement and compare sequential, parallel, and distributed TCP port scanning techniques.
The project demonstrates network discovery, multithreading, independent worker processes, performance benchmarking, automated testing, report generation, and performance visualization.
## Project Information
| Item | Details |
|---|---|
| Project Name | Parallel and Distributed Network Scanner |
| Language | Java 21 |
| Build Tool | Apache Maven |
| IDE | Visual Studio Code |
| Testing Framework | JUnit 5 |
| Chart Library | JFreeChart |
| Network Protocol | TCP |
## Features
### 1. Network Discovery
- Accepts IPv4 CIDR ranges.
- Attempts to identify reachable hosts.
- Validates network addresses and timeouts.
- Supports up to 256 addresses per discovery request.
### 2. Sequential TCP Scanning
- Scans ports one at a time.
- Uses Java Socket connections.
- Records port status and scanning duration.
- Identifies common services using port-number mapping.
### 3. Parallel TCP Scanning
- Uses ExecutorService.
- Executes scanning tasks concurrently.
- Uses Callable and Future.
- Supports configurable thread counts.
### 4. Distributed TCP Scanning
- Implements a master-worker architecture.
- Starts independent worker JVM processes.
- Uses ServerSocket and Socket for communication.
- Distributes tasks among available workers.
- Collects worker results.
- Supports worker availability handling and task reassignment.
The current implementation starts worker processes locally on the same computer.
### 5. Performance Benchmarking
- Compares sequential, parallel, and distributed scanning.
- Measures execution time using System.nanoTime().
- Calculates speedup and efficiency.
- Displays worker workload information.
- Performs warm-up executions.
### 6. Performance Visualization
Uses JFreeChart to generate:
- Execution time comparison
- Speedup comparison
- Efficiency comparison
### 7. Report Export
Exports scan results into:
- CSV
- JSON
### 8. Automated Testing
Uses JUnit 5 to test the application's main modules.
The latest recorded test execution completed with 89 passing tests and zero failures.
## Technology Stack
| Technology | Purpose |
|---|---|
| Java 21 | Application development |
| Maven | Build and dependency management |
| ExecutorService | Multithreading |
| Callable and Future | Concurrent task execution |
| Socket and ServerSocket | TCP communication |
| ProcessBuilder | Worker process management |
| JUnit 5 | Automated testing |
| JFreeChart | Performance charts |
| CSV and JSON | Report generation |
| Git and GitHub | Version control |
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
│   ├── PROJECT_DOCUMENTATION.md
│   └── TESTING_AND_BENCHMARKING.md
├── input/
├── output/
├── presentation/
├── screenshots/
├── pom.xml
├── README.md
└── .gitignore
```
## Requirements
Install the following software:
1. JDK 21
2. Apache Maven
3. Git
4. Visual Studio Code (recommended)
Verify Java:
```powershell
java -version
javac -version
```
Verify Maven:
```powershell
mvn -version
```
## Installation
Clone the repository:
```powershell
git clone <YOUR_GITHUB_REPOSITORY_URL>
```
Open the project directory:
```powershell
cd ParallelDistributedNetworkScanner
```
## Build the Project
Compile the application:
```powershell
mvn clean compile
```
## Run Automated Tests
Execute all JUnit tests:
```powershell
mvn clean test
```
Latest recorded result:
| Metric | Result |
|---|---:|
| Total Tests | 89 |
| Passed | 89 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build | SUCCESS |
## Run the Application
Start the console application:
```powershell
mvn exec:java "-Dexec.mainClass=com.networkscanner.scanner.Main"
```
## Application Menu
The application provides the following options:
| Option | Function |
|---:|---|
| 1 | Network Discovery |
| 2 | Sequential Port Scanning |
| 3 | Parallel Port Scanning |
| 4 | Distributed Port Scanning |
| 5 | Compare Performance |
| 6 | View Scan Results |
| 7 | Export Scan Report |
| 8 | View Performance Graphs |
| 9 | Exit |
Follow the prompts displayed in the console to configure each operation.
## Generated Output
The application can generate:
| File | Description |
|---|---|
| scan-report.csv | CSV scan report |
| scan-report.json | JSON scan report |
| execution_time_chart.png | Execution time comparison |
| speedup_chart.png | Speedup comparison |
| efficiency_chart.png | Efficiency comparison |
Generated files are stored in the `output/` directory.
## Documentation
Additional project documentation:
- [Technical Project Documentation](docs/PROJECT_DOCUMENTATION.md)
- [Testing and Benchmarking Report](docs/TESTING_AND_BENCHMARKING.md)
## Benchmarking Notes
Benchmark results depend on workload size, network conditions, JVM behavior, and system load.
Distributed scanning has additional process startup and communication overhead. For small workloads, it may be slower than sequential or parallel scanning.
Speedup is calculated as:
```text
Speedup = Sequential Execution Time / Concurrent Execution Time
```
Efficiency is calculated as:
```text
Efficiency = (Speedup / Number of Workers) * 100
```
## Security Considerations
This application is intended for educational use and authorized network testing.
Only scan systems and networks for which you have permission. Use reasonable port ranges, connection timeouts, and concurrency settings.
## Limitations
- Network discovery may be affected by firewalls and host reachability.
- Service names are inferred from port numbers rather than verified through service banners.
- Distributed workers currently run as local JVM processes.
- Small benchmark workloads may produce unstable performance measurements.
- GPU acceleration is not implemented.
## Project Purpose
This project demonstrates practical concepts from parallel and distributed computing through a Java-based network scanning application.
