
package com.networkscanner.distributed;

import com.networkscanner.model.ScanTask;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.List;

public class DistributedFailoverTest {

    public static void main(String[] args) {

        System.out.println("========== DISTRIBUTED FAILOVER TEST ==========");

        DistributedMaster master = new DistributedMaster();

        List<ServerSocket> openServers = new ArrayList<>();

        try {

            List<ScanTask> tasks = new ArrayList<>();

            List<Integer> closedPorts = new ArrayList<>();

            try {

                for (int i = 0; i < 2; i++) {
                    openServers.add(new ServerSocket(0));
                }

                for (int i = 0; i < 2; i++) {

                    int port;

                    try (ServerSocket temporaryServer = new ServerSocket(0)) {
                        port = temporaryServer.getLocalPort();
                    }

                    closedPorts.add(port);
                }

                tasks.add(new ScanTask(
                        "127.0.0.1",
                        openServers.get(0).getLocalPort(),
                        2000
                ));

                tasks.add(new ScanTask(
                        "127.0.0.1",
                        closedPorts.get(0),
                        2000
                ));

                tasks.add(new ScanTask(
                        "127.0.0.1",
                        openServers.get(1).getLocalPort(),
                        2000
                ));

                tasks.add(new ScanTask(
                        "127.0.0.1",
                        closedPorts.get(1),
                        2000
                ));

                System.out.println("\nStarting 2 workers...");

                master.startWorkers(2);

                System.out.println("\nSimulating Worker-1 failure...");

                master.stopWorkerById("Worker-1");

                System.out.println("\nDistributing tasks to available workers...");

                List<String> results = master.distributeTasks(tasks);

                int openCount = 0;
                int closedCount = 0;

                System.out.println("\n========== FAILOVER RESULTS ==========");

                for (String result : results) {

                    System.out.println(result);

                    String[] values = result.split("\\|");

                    if (values.length >= 3) {

                        if (values[2].equals("OPEN")) {
                            openCount++;
                        } else if (values[2].equals("CLOSED")) {
                            closedCount++;
                        }
                    }
                }

                System.out.println("\nTotal Tasks: " + results.size());
                System.out.println("Open Ports: " + openCount);
                System.out.println("Closed Ports: " + closedCount);

                System.out.println("\nWorker Status:");

                List<String> workloads = master.getWorkerWorkloads();

                for (String workload : workloads) {
                    System.out.println(workload);
                }

                boolean passed =
                        results.size() == 4
                        && openCount == 2
                        && closedCount == 2
                        && workloads.size() == 2
                        && workloads.get(0).contains("Unavailable")
                        && workloads.get(1).contains("4 tasks, Available");

                if (passed) {
                    System.out.println("\nDistributed failover test passed.");
                } else {
                    System.out.println("\nDistributed failover test failed.");
                }

            } finally {

                master.shutdownWorkers();
            }

        } catch (Exception e) {

            System.out.println(
                    "\nFailover test error: " + e.getMessage()
            );

            e.printStackTrace();

        } finally {

            for (ServerSocket server : openServers) {

                try {
                    server.close();
                } catch (IOException e) {
                    System.out.println("Error closing test server.");
                }
            }
        }

        System.out.println("\n==============================================");
    }
}

