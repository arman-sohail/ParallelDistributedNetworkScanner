
package com.networkscanner.scanner;

import com.networkscanner.model.ScanResult;
import com.networkscanner.model.ScanStatus;

import java.io.IOException;
import java.net.ServerSocket;

public class PortScannerTest {

    public static void main(String[] args) {

        System.out.println("========== TCP PORT SCANNER TEST ==========");

        testOpenPort();

        testClosedPort();

        testServiceDetection();

        testInvalidPort();

        System.out.println("\n============================================");
    }

    private static void testOpenPort() {

        System.out.println("\nTest 1: Open TCP Port");

        try (ServerSocket server = new ServerSocket(0)) {

            int port = server.getLocalPort();

            ScanResult result =
                    PortScanner.scanPort("127.0.0.1", port, 2000);

            System.out.println(result);

            if (result.getStatus() == ScanStatus.OPEN) {
                System.out.println("Open port test passed.");
            } else {
                System.out.println("Open port test failed.");
            }

        } catch (IOException e) {

            System.out.println("Test error: " + e.getMessage());
        }
    }

    private static void testClosedPort() {

        System.out.println("\nTest 2: Closed TCP Port");

        int port;

        try (ServerSocket server = new ServerSocket(0)) {

            port = server.getLocalPort();

        } catch (IOException e) {

            System.out.println("Could not reserve test port.");
            return;
        }

        ScanResult result =
                PortScanner.scanPort("127.0.0.1", port, 2000);

        System.out.println(result);

        if (result.getStatus() == ScanStatus.CLOSED) {
            System.out.println("Closed port test passed.");
        } else {
            System.out.println("Closed port test result: "
                    + result.getStatus());
        }
    }

    private static void testServiceDetection() {

        System.out.println("\nTest 3: Service Detection");

        String service = ServiceDetector.getServiceName(80);

        System.out.println("Port 80 service: " + service);

        if ("HTTP".equals(service)) {
            System.out.println("Service detection test passed.");
        } else {
            System.out.println("Service detection test failed.");
        }
    }

    private static void testInvalidPort() {

        System.out.println("\nTest 4: Invalid Port");

        try {

            PortScanner.scanPort("127.0.0.1", 70000, 2000);

            System.out.println("Invalid port test failed.");

        } catch (IllegalArgumentException e) {

            System.out.println("Invalid port rejected successfully.");
        }
    }
}
