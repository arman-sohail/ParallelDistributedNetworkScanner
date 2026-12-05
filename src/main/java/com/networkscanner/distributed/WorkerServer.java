
package com.networkscanner.distributed;

import com.networkscanner.model.ScanResult;
import com.networkscanner.scanner.PortScanner;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class WorkerServer {

    public static void startServer(int port, String workerId) {

        System.out.println(workerId + " starting on port " + port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println(workerId + " is ready and waiting for master.");

            try (Socket clientSocket = serverSocket.accept();
                 BufferedReader input = new BufferedReader(
                         new InputStreamReader(clientSocket.getInputStream()));
                 PrintWriter output = new PrintWriter(
                         clientSocket.getOutputStream(), true)) {

                System.out.println(workerId + " connected to master.");

                String task;

                while ((task = input.readLine()) != null) {

                    if (task.equals("STOP")) {
                        break;
                    }

                    try {

                        String[] values = task.split("\\|");

                        if (values.length != 3) {
                            output.println("ERROR|Invalid task format");
                            continue;
                        }

                        String host = values[0];
                        int portNumber = Integer.parseInt(values[1]);
                        int timeout = Integer.parseInt(values[2]);

                        ScanResult result = PortScanner.scanPort(
                                host,
                                portNumber,
                                timeout
                        );

                        String response =
                                result.getTargetHost() + "|"
                                + result.getPort() + "|"
                                + result.getStatus() + "|"
                                + result.getDurationNanos() + "|"
                                + result.getServiceName();

                        output.println(response);

                        System.out.println(
                                workerId + " completed: " + response
                        );

                    } catch (Exception e) {

                        output.println("ERROR|" + e.getMessage());
                    }
                }

                System.out.println(workerId + " disconnected from master.");
            }

        } catch (IOException e) {

            System.out.println(
                    workerId + " server error: " + e.getMessage()
            );
        }

        System.out.println(workerId + " stopped.");
    }

    public static void main(String[] args) {

        if (args.length != 2) {
            System.out.println(
                    "Usage: WorkerServer <port> <workerId>"
            );
            return;
        }

        int port = Integer.parseInt(args[0]);
        String workerId = args[1];

        startServer(port, workerId);
    }
}
