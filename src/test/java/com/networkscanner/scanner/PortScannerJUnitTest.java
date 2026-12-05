
package com.networkscanner.scanner;

import com.networkscanner.model.ScanResult;
import com.networkscanner.model.ScanStatus;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ServerSocket;

import static org.junit.jupiter.api.Assertions.*;

class PortScannerJUnitTest {

    @Test
    void shouldDetectOpenPort() throws IOException {

        try (ServerSocket serverSocket = new ServerSocket(0)) {

            int port = serverSocket.getLocalPort();

            ScanResult result = PortScanner.scanPort(
                    "127.0.0.1",
                    port,
                    2000
            );

            assertEquals(ScanStatus.OPEN, result.getStatus());
            assertTrue(result.getDurationNanos() >= 0);
        }
    }

    @Test
    void shouldDetectClosedPort() throws IOException {

        int port;

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            port = serverSocket.getLocalPort();
        }

        ScanResult result = PortScanner.scanPort(
                "127.0.0.1",
                port,
                2000
        );

        assertEquals(ScanStatus.CLOSED, result.getStatus());
    }

    @Test
    void shouldRejectEmptyHost() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PortScanner.scanPort("", 80, 2000)
        );
    }

    @Test
    void shouldRejectNullHost() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PortScanner.scanPort(null, 80, 2000)
        );
    }

    @Test
    void shouldRejectInvalidPort() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PortScanner.scanPort("127.0.0.1", 0, 2000)
        );
    }

    @Test
    void shouldRejectInvalidTimeout() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PortScanner.scanPort("127.0.0.1", 80, 0)
        );
    }
}
