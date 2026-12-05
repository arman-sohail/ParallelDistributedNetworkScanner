
package com.networkscanner.distributed;

import com.networkscanner.model.ScanTask;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.List;

public class DistributedMasterTest {

    public static void main(String[] args) {

        System.out.println("========== DISTRIBUTED SCANNER TEST ==========");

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

                int workerCount = 2;

                System.out.println("\nStarting " + workerCount + " workers...");

                master.startWorkers(workerCount);

                System.out.println("\nDistributing scanning tasks...");

                List<String> results = master.distributeTasks(tasks);

                System.out.println("\n========== FINAL RESULTS ==========");

                int openCount = 0;
                int closedCount = 0;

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
                System.out.println("Workers: " + workerCount);

                System.out.println("\nWorker Workloads:");

                List<String> workloads = master.getWorkerWorkloads();

                for (String workload : workloads) {
                    System.out.println(workload);
                }

                System.out.println(
                        "\nDistributed Execution Time: "
                        + master.getExecutionTimeMillis()
                        + " ms"
                );

                System.out.println("Open Ports: " + openCount);
                System.out.println("Closed Ports: " + closedCount);

                boolean balancedWorkload =
                        workloads.size() == workerCount
                        && workloads.stream().allMatch(
                                workload -> workload.endsWith("2 tasks")
                        );

                if (results.size() == 4
                        && openCount == 2
                        && closedCount == 2
                        && balancedWorkload) {

                    System.out.println(
                            "\nDistributed scanner test passed."
                    );

                } else {

                    System.out.println(
                            "\nDistributed scanner test failed."
                    );
                }

            } finally {

                master.shutdownWorkers();
            }

        } catch (Exception e) {

            System.out.println(
                    "\nDistributed test error: " + e.getMessage()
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
