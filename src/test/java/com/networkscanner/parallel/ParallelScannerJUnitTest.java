
package com.networkscanner.parallel;

import com.networkscanner.model.ScanResult;
import com.networkscanner.model.ScanTask;
import com.networkscanner.model.ScanStatus;
import org.junit.jupiter.api.Test;

import java.net.ServerSocket;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParallelScannerJUnitTest {

    @Test
    void shouldScanOpenAndClosedPortsInParallel() throws Exception {

        ServerSocket serverSocket1 = new ServerSocket(0);
        ServerSocket serverSocket2 = new ServerSocket(0);

        int openPort1 = serverSocket1.getLocalPort();
        int openPort2 = serverSocket2.getLocalPort();

        ServerSocket temporarySocket1 = new ServerSocket(0);
        int closedPort1 = temporarySocket1.getLocalPort();
        temporarySocket1.close();

        ServerSocket temporarySocket2 = new ServerSocket(0);
        int closedPort2 = temporarySocket2.getLocalPort();
        temporarySocket2.close();

        List<ScanTask> tasks = Arrays.asList(
                new ScanTask("127.0.0.1", openPort1, 1000),
                new ScanTask("127.0.0.1", closedPort1, 1000),
                new ScanTask("127.0.0.1", openPort2, 1000),
                new ScanTask("127.0.0.1", closedPort2, 1000)
        );

        ParallelScanner scanner = new ParallelScanner();

        try {
            List<ScanResult> results = scanner.scanTasks(tasks, 4);

            assertEquals(4, results.size());

            assertEquals(ScanStatus.OPEN, results.get(0).getStatus());
            assertEquals(ScanStatus.CLOSED, results.get(1).getStatus());
            assertEquals(ScanStatus.OPEN, results.get(2).getStatus());
            assertEquals(ScanStatus.CLOSED, results.get(3).getStatus());

        } finally {
            serverSocket1.close();
            serverSocket2.close();
        }
    }

    @Test
    void shouldRejectNullTaskList() {

        ParallelScanner scanner = new ParallelScanner();

        assertThrows(
                IllegalArgumentException.class,
                () -> scanner.scanTasks(null, 4)
        );
    }

    @Test
    void shouldRejectEmptyTaskList() {

        ParallelScanner scanner = new ParallelScanner();

        assertThrows(
                IllegalArgumentException.class,
                () -> scanner.scanTasks(List.of(), 4)
        );
    }

    @Test
    void shouldRejectZeroThreads() {

        ParallelScanner scanner = new ParallelScanner();

        assertThrows(
                IllegalArgumentException.class,
                () -> scanner.scanTasks(
                        List.of(new ScanTask("127.0.0.1", 80, 1000)),
                        0
                )
        );
    }

    @Test
    void shouldRejectMoreThan256Threads() {

        ParallelScanner scanner = new ParallelScanner();

        assertThrows(
                IllegalArgumentException.class,
                () -> scanner.scanTasks(
                        List.of(new ScanTask("127.0.0.1", 80, 1000)),
                        257
                )
        );
    }

    @Test
    void shouldRecordExecutionTime() throws Exception {

        ServerSocket serverSocket = new ServerSocket(0);

        List<ScanTask> tasks = List.of(
                new ScanTask("127.0.0.1", serverSocket.getLocalPort(), 1000)
        );

        ParallelScanner scanner = new ParallelScanner();

        try {
            scanner.scanTasks(tasks, 2);

            assertTrue(scanner.getExecutionTimeNanos() > 0);
            assertTrue(scanner.getExecutionTimeMillis() > 0);

        } finally {
            serverSocket.close();
        }
    }
}
