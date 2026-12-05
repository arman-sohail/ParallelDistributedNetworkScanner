
package com.networkscanner.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModelJUnitTest {

    @Test
    void shouldCreateScanTask() {

        ScanTask task = new ScanTask("127.0.0.1", 8080, 1000);

        assertEquals("127.0.0.1", task.getTargetHost());
        assertEquals(8080, task.getPort());
        assertEquals(1000, task.getTimeoutMillis());
        assertTrue(task.toString().contains("127.0.0.1"));
    }

    @Test
    void shouldCreateOpenScanResult() {

        ScanResult result = new ScanResult(
                "127.0.0.1",
                8080,
                ScanStatus.OPEN,
                1500000,
                "HTTP Alternate"
        );

        assertEquals("127.0.0.1", result.getTargetHost());
        assertEquals(8080, result.getPort());
        assertEquals(ScanStatus.OPEN, result.getStatus());
        assertEquals(1500000, result.getDurationNanos());
        assertEquals(1.5, result.getDurationMillis(), 0.001);
        assertEquals("HTTP Alternate", result.getServiceName());
        assertTrue(result.isOpen());
        assertTrue(result.toString().contains("OPEN"));
    }

    @Test
    void shouldCreateClosedScanResult() {

        ScanResult result = new ScanResult(
                "127.0.0.1",
                9999,
                ScanStatus.CLOSED,
                2000000,
                "Unknown"
        );

        assertFalse(result.isOpen());
        assertEquals(ScanStatus.CLOSED, result.getStatus());
    }

    @Test
    void shouldCreateWorkerInfo() {

        WorkerInfo worker = new WorkerInfo(
                "Worker-1",
                "127.0.0.1",
                5000
        );

        assertEquals("Worker-1", worker.getWorkerId());
        assertEquals("127.0.0.1", worker.getHost());
        assertEquals(5000, worker.getPort());
        assertFalse(worker.isActive());
        assertTrue(worker.toString().contains("Worker-1"));
    }

    @Test
    void shouldUpdateWorkerStatus() {

        WorkerInfo worker = new WorkerInfo(
                "Worker-2",
                "127.0.0.1",
                5001
        );

        worker.setActive(true);

        assertTrue(worker.isActive());

        worker.setActive(false);

        assertFalse(worker.isActive());
    }
}
