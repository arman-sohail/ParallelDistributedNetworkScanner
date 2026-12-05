
package com.networkscanner.distributed;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class WorkerServerTest {

    public static void main(String[] args) {

        System.out.println("========== WORKER SERVER TEST ==========");

        try {

            int workerPort;

            try (ServerSocket temporarySocket = new ServerSocket(0)) {
                workerPort = temporarySocket.getLocalPort();
            }

            Thread workerThread = new Thread(
                    () -> WorkerServer.startServer(
                            workerPort,
                            "Worker-Test-1"
                    )
            );

            workerThread.start();

            Socket masterSocket = null;

            for (int attempt = 0; attempt < 30; attempt++) {

                try {

                    masterSocket = new Socket(
                            "127.0.0.1",
                            workerPort
                    );

                    break;

                } catch (IOException e) {

                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException interruptedException) {
                        Thread.currentThread().interrupt();
                        throw new IllegalStateException(
                                "Test interrupted.", interruptedException
                        );
                    }
                }
            }

            if (masterSocket == null) {
                throw new IOException("Worker server did not start.");
            }

            try (Socket socket = masterSocket;
                 PrintWriter output = new PrintWriter(
                         socket.getOutputStream(), true);
                 BufferedReader input = new BufferedReader(
                         new InputStreamReader(socket.getInputStream()))) {

                System.out.println("\nMaster connected to worker.");

                output.println("127.0.0.1|80|2000");

                String response = input.readLine();

                System.out.println("\nResponse received from worker:");
                System.out.println(response);

                if (response != null
                        && response.startsWith("127.0.0.1|80|")) {

                    System.out.println("\nWorker communication test passed.");

                } else {

                    System.out.println("\nWorker communication test failed.");
                }

                output.println("STOP");
            }

            workerThread.join(3000);

            if (workerThread.isAlive()) {
                System.out.println("Worker thread did not stop in time.");
            }

        } catch (Exception e) {

            System.out.println("Test error: " + e.getMessage());
        }

        System.out.println("\n========================================");
    }
}
