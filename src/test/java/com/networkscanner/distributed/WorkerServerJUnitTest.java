
package com.networkscanner.distributed;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.*;

class WorkerServerJUnitTest {

    @Test
    void shouldHandleTasksAndReturnResponses() throws Exception {

        ServerSocket openServer = new ServerSocket(0);
        int openPort = openServer.getLocalPort();

        ServerSocket temporaryServer = new ServerSocket(0);
        int closedPort = temporaryServer.getLocalPort();
        temporaryServer.close();

        ServerSocket portFinder = new ServerSocket(0);
        int workerPort = portFinder.getLocalPort();
        portFinder.close();

        Thread workerThread = new Thread(
                () -> WorkerServer.startServer(workerPort, "Test-Worker")
        );

        workerThread.setDaemon(true);
        workerThread.start();

        try (Socket masterSocket = connectToWorker(workerPort);
             PrintWriter output = new PrintWriter(
                     masterSocket.getOutputStream(), true);
             BufferedReader input = new BufferedReader(
                     new java.io.InputStreamReader(
                             masterSocket.getInputStream()))) {

            masterSocket.setSoTimeout(5000);

            output.println("INVALID_TASK");

            String invalidResponse = input.readLine();

            assertNotNull(invalidResponse);
            assertTrue(invalidResponse.startsWith("ERROR|"));

            output.println(
                    "127.0.0.1|" + openPort + "|1000"
            );

            String openResponse = input.readLine();

            assertNotNull(openResponse);

            String[] openValues = openResponse.split("\\|", -1);

            assertEquals(5, openValues.length);
            assertEquals("127.0.0.1", openValues[0]);
            assertEquals(String.valueOf(openPort), openValues[1]);
            assertEquals("OPEN", openValues[2]);

            output.println(
                    "127.0.0.1|" + closedPort + "|1000"
            );

            String closedResponse = input.readLine();

            assertNotNull(closedResponse);

            String[] closedValues = closedResponse.split("\\|", -1);

            assertEquals(5, closedValues.length);
            assertEquals("127.0.0.1", closedValues[0]);
            assertEquals(String.valueOf(closedPort), closedValues[1]);
            assertEquals("CLOSED", closedValues[2]);

            output.println("STOP");

        } finally {
            openServer.close();
        }

        workerThread.join(3000);

        assertFalse(workerThread.isAlive());
    }

    private Socket connectToWorker(int port) throws Exception {

        Exception lastException = null;

        for (int attempt = 0; attempt < 50; attempt++) {

            Socket socket = new Socket();

            try {
                socket.connect(
                        new InetSocketAddress("127.0.0.1", port),
                        200
                );

                return socket;

            } catch (Exception e) {

                lastException = e;
                socket.close();

                Thread.sleep(100);
            }
        }

        throw new IllegalStateException(
                "Could not connect to worker server.",
                lastException
        );
    }
}

