# Testing and Benchmarking Report
## Parallel and Distributed Network Scanner
## 1. Introduction
This document records the automated testing, manual verification, and performance benchmarking performed for the project.
## 2. Automated Testing Environment
| Component | Configuration |
|---|---|
| Java | JDK 21 |
| Build Tool | Apache Maven |
| Testing Framework | JUnit 5 |
| Operating System | Windows 11 |
| Test Execution | Maven Surefire |
## 3. Automated Test Results
The latest recorded test execution completed successfully.
| Metric | Result |
|---|---:|
| Total Tests | 89 |
| Passed | 89 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build Status | SUCCESS |
Command used:
`powershell
mvn clean test
`
## 4. Test Coverage by Module
| Module | Test Cases |
|---|---|
| Input Validation | 8 |
| Port Scanner | 6 |
| Sequential Scanner | 4 |
| Parallel Scanner | 6 |
| Worker Server | 1 |
| Distributed Master | 5 |
| Distributed Failover | 1 |
| Benchmark Runner | 6 |
| Performance Charts | 6 |
| Network Discovery | 10 |
| Service Detector | 7 |
| Data Models | 5 |
| Network Utilities | 7 |
| CSV Exporter | 8 |
| JSON Exporter | 9 |
| **Total** | **89** |
## 5. Manual Functional Testing
The following application functions were manually tested.
| Test | Feature | Expected Result | Observed Result |
|---|---|---|---|
| 1 | Network Discovery | Identify reachable host | Passed |
| 2 | Sequential Scanning | Scan requested TCP ports | Passed |
| 3 | Parallel Scanning | Scan ports using multiple threads | Passed |
| 4 | Distributed Scanning | Distribute tasks to worker processes | Passed |
| 5 | Benchmarking | Compare scanning approaches | Passed |
| 6 | View Scan Results | Display collected results | Passed |
| 7 | CSV Export | Generate CSV report | Passed |
| 8 | JSON Export | Generate JSON report | Passed |
| 9 | Performance Charts | Generate PNG charts | Passed |
| 10 | Application Exit | Exit normally | Passed |
## 6. Manual Test Configuration
The local testing configuration used:
- Target host: 127.0.0.1
- TCP ports: 80–82
- Connection timeout: 1000 milliseconds
- Parallel thread count: 4
- Distributed worker count: 2
The tested ports were closed on the local machine during the sequential, parallel, and distributed scanning checks.
The distributed integration tests also used local server sockets to verify successful OPEN and CLOSED results.
## 7. Benchmarking Methodology
BenchmarkRunner executes sequential, parallel, and distributed scanning using the same task workload.
Warm-up executions are performed before measured executions.
Elapsed time is measured using System.nanoTime().
The benchmark reports:
- Sequential execution time
- Parallel execution time
- Distributed execution time
- Speedup
- Parallel efficiency
- Distributed worker workloads
## 8. Benchmark Formulas
Speedup:
Speedup = Sequential Execution Time / Concurrent Execution Time
Efficiency:
Efficiency = (Speedup / Number of Workers) × 100
The worker count represents the configured thread count for parallel execution and worker-process count for distributed execution.
## 9. Benchmark Observations
The manual benchmark confirmed that all three scanning modes execute and report their measurements.
Parallel scanning can reduce execution time when multiple independent tasks are available.
Distributed scanning introduces additional process startup and socket communication overhead. Consequently, it may be slower for small workloads.
Benchmark measurements can vary because of JVM warm-up, operating-system scheduling, network latency, and workload size.
A small test workload should not be treated as a reliable performance comparison.
## 10. Generated Reports and Charts
The application generated the following report files:
- output/scan-report.csv
- output/scan-report.json
The performance chart module generates:
- output/execution_time_chart.png
- output/speedup_chart.png
- output/efficiency_chart.png
PNG file signatures were checked after chart generation.
## 11. Known Testing Limitations
- Network discovery relies on host reachability and may be affected by firewall rules.
- Tests use localhost and do not establish performance across separate physical computers.
- The failover test verifies reassignment when a worker is unavailable before task distribution; it does not simulate a worker crashing during an active scan.
- Benchmark measurements are not a substitute for repeated large-scale experiments.
- No GPU acceleration is implemented.
## 12. Conclusion
The automated test suite and manual functional checks verify the main application modules.
All 89 recorded JUnit tests passed with no failures, errors, or skipped tests. The application also completed the documented manual scanning, benchmarking, export, visualization, and exit checks.
