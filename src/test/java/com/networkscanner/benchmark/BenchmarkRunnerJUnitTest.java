
package com.networkscanner.benchmark;

import com.networkscanner.model.BenchmarkResult;
import com.networkscanner.model.ScanTask;
import org.junit.jupiter.api.Test;

import java.net.ServerSocket;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BenchmarkRunnerJUnitTest {

    @Test
    void shouldRunAllBenchmarkModesAndCollectResults()
            throws Exception {

        ServerSocket openServer1 = new ServerSocket(0);
        ServerSocket openServer2 = new ServerSocket(0);

        int openPort1 = openServer1.getLocalPort();
        int openPort2 = openServer2.getLocalPort();

        ServerSocket temporaryServer1 = new ServerSocket(0);
        int closedPort1 = temporaryServer1.getLocalPort();
        temporaryServer1.close();

        ServerSocket temporaryServer2 = new ServerSocket(0);
        int closedPort2 = temporaryServer2.getLocalPort();
        temporaryServer2.close();

        List<ScanTask> tasks = List.of(
                new ScanTask("127.0.0.1", openPort1, 1000),
                new ScanTask("127.0.0.1", closedPort1, 1000),
                new ScanTask("127.0.0.1", openPort2, 1000),
                new ScanTask("127.0.0.1", closedPort2, 1000)
        );

        BenchmarkRunner runner = new BenchmarkRunner();

        try {

            List<BenchmarkResult> results =
                    runner.runBenchmark(tasks, 2, 2);

            assertEquals(3, results.size());

            assertEquals("Sequential", results.get(0).getScanMode());
            assertEquals("Parallel", results.get(1).getScanMode());
            assertEquals("Distributed", results.get(2).getScanMode());

            for (BenchmarkResult result : results) {

                assertEquals(4, result.getTotalTasks());
                assertEquals(2, result.getOpenPorts());
                assertEquals(2, result.getClosedPorts());

                assertTrue(result.getExecutionTimeNanos() > 0);
                assertTrue(result.getExecutionTimeMillis() > 0);
                assertTrue(result.getSpeedup() > 0);
                assertTrue(result.getEfficiency() > 0);
            }

            assertEquals(3, runner.getBenchmarkResults().size());

        } finally {

            openServer1.close();
            openServer2.close();
        }
    }

    @Test
    void shouldRejectNullTaskList() {

        BenchmarkRunner runner = new BenchmarkRunner();

        assertThrows(
                IllegalArgumentException.class,
                () -> runner.runBenchmark(null, 2, 2)
        );
    }

    @Test
    void shouldRejectEmptyTaskList() {

        BenchmarkRunner runner = new BenchmarkRunner();

        assertThrows(
                IllegalArgumentException.class,
                () -> runner.runBenchmark(List.of(), 2, 2)
        );
    }

    @Test
    void shouldRejectInvalidThreadCount() {

        BenchmarkRunner runner = new BenchmarkRunner();

        List<ScanTask> tasks = List.of(
                new ScanTask("127.0.0.1", 80, 1000)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> runner.runBenchmark(tasks, 0, 2)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> runner.runBenchmark(tasks, 257, 2)
        );
    }

    @Test
    void shouldRejectInvalidWorkerCount() {

        BenchmarkRunner runner = new BenchmarkRunner();

        List<ScanTask> tasks = List.of(
                new ScanTask("127.0.0.1", 80, 1000)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> runner.runBenchmark(tasks, 2, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> runner.runBenchmark(tasks, 2, 17)
        );
    }

    @Test
    void shouldReturnIndependentBenchmarkResultsList() {

        BenchmarkRunner runner = new BenchmarkRunner();

        List<BenchmarkResult> results =
                runner.getBenchmarkResults();

        assertNotNull(results);
        assertTrue(results.isEmpty());

        results.clear();

        assertTrue(runner.getBenchmarkResults().isEmpty());
    }
}

