
package com.networkscanner.scanner;

import com.networkscanner.model.ScanResult;
import com.networkscanner.model.ScanStatus;
import com.networkscanner.utils.InputValidator;

import java.io.IOException;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class PortScanner {

    public static ScanResult scanPort(
            String targetHost,
            int port,
            int timeoutMillis) {

        if (targetHost == null || targetHost.isBlank()) {
            throw new IllegalArgumentException("Target host cannot be empty.");
        }

        if (!InputValidator.isValidPort(port)) {
            throw new IllegalArgumentException("Invalid port number.");
        }

        if (!InputValidator.isValidTimeout(timeoutMillis)) {
            throw new IllegalArgumentException("Invalid timeout value.");
        }

        long startTime = System.nanoTime();

        ScanStatus status;

        try (Socket socket = new Socket()) {

            socket.connect(
                    new InetSocketAddress(targetHost, port),
                    timeoutMillis
            );

            status = ScanStatus.OPEN;

        } catch (SocketTimeoutException e) {

            status = ScanStatus.FILTERED;

        } catch (ConnectException e) {

            status = ScanStatus.CLOSED;

        } catch (IOException e) {

            status = ScanStatus.ERROR;
        }

        long duration = System.nanoTime() - startTime;

        String serviceName = ServiceDetector.getServiceName(port);

        return new ScanResult(
                targetHost,
                port,
                status,
                duration,
                serviceName
        );
    }
}
