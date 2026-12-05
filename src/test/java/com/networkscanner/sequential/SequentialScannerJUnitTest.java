
package com.networkscanner.sequential;

import com.networkscanner.model.ScanResult;
import com.networkscanner.model.ScanTask;
import com.networkscanner.model.ScanStatus;
import org.junit.jupiter.api.Test;

import java.net.ServerSocket;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SequentialScannerJUnitTest {

    @Test
    void shouldScanOpenAndClosedPorts() throws Exception {

        ServerSocket serverSocket = new ServerSocket(0);
        int openPort = serverSocket.getLocalPort();

        ServerSocket temporarySocket = new ServerSocket(0);
        int closedPort = temporarySocket.getLocalPort();
        temporarySocket.close();

        List<ScanTask> tasks = Arrays.asList(
                new ScanTask("127.0.0.1", openPort, 1000),
                new ScanTask("127.0.0.1", closedPort, 1000)
        );

        SequentialScanner scanner = new SequentialScanner();

        try {
            List<ScanResult> results = scanner.scanTasks(tasks);

            assertEquals(2, results.size());
            assertEquals(ScanStatus.OPEN, results.get(0).getStatus());
            assertEquals(ScanStatus.CLOSED, results.get(1).getStatus());

        } finally {
            serverSocket.close();
        }
    }

    @Test
    void shouldRejectNullTaskList() {

        SequentialScanner scanner = new SequentialScanner();

        assertThrows(
                IllegalArgumentException.class,
                () -> scanner.scanTasks(null)
        );
    }

    @Test
    void shouldRejectEmptyTaskList() {

        SequentialScanner scanner = new SequentialScanner();

        assertThrows(
                IllegalArgumentException.class,
                () -> scanner.scanTasks(List.of())
        );
    }

    @Test
    void shouldRecordExecutionTime() throws Exception {

        ServerSocket serverSocket = new ServerSocket(0);

        List<ScanTask> tasks = List.of(
                new ScanTask("127.0.0.1", serverSocket.getLocalPort(), 1000)
        );

        SequentialScanner scanner = new SequentialScanner();

        try {
            scanner.scanTasks(tasks);

            assertTrue(scanner.getExecutionTimeNanos() > 0);
            assertTrue(scanner.getExecutionTimeMillis() > 0);

        } finally {
            serverSocket.close();
        }
    }
}

