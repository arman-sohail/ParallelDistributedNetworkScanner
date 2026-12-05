
package com.networkscanner.distributed;

import com.networkscanner.model.ScanTask;
import org.junit.jupiter.api.Test;

import java.net.ServerSocket;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DistributedFailoverJUnitTest {

    @Test
    void shouldReassignTasksWhenWorkerBecomesUnavailable()
            throws Exception {

        ServerSocket openServer1 = new ServerSocket(0);
        ServerSocket openServer2 = new ServerSocket(0);

        int openPort1 = openServer1.getLocalPort();
        int openPort2 = openServer2.getLocalPort();

        ServerSocket temporaryServer1 = new ServerSocket(0);
        int closedPort1 = temporaryServer1.getLocalPort();
        temporaryServer1.close();

        ServerSocket temporaryServer2 = new ServerSocket(0);
        int closedPort2 = temporaryServer2.getLocalPort();
        temporaryServer2.close();

        List<ScanTask> tasks = List.of(
                new ScanTask("127.0.0.1", openPort1, 1000),
                new ScanTask("127.0.0.1", closedPort1, 1000),
                new ScanTask("127.0.0.1", openPort2, 1000),
                new ScanTask("127.0.0.1", closedPort2, 1000)
        );

        DistributedMaster master = new DistributedMaster();

        try {
            master.startWorkers(2);

            master.stopWorkerById("Worker-1");

            List<String> results = master.distributeTasks(tasks);

            assertEquals(4, results.size());

            assertTrue(results.get(0).contains("|OPEN|"));
            assertTrue(results.get(1).contains("|CLOSED|"));
            assertTrue(results.get(2).contains("|OPEN|"));
            assertTrue(results.get(3).contains("|CLOSED|"));

            List<String> workloads = master.getWorkerWorkloads();

            assertEquals(2, workloads.size());

            assertTrue(workloads.stream().anyMatch(
                    workload -> workload.contains("Worker-1")
                            && workload.contains("0 tasks")
                            && workload.contains("Unavailable")
            ));

            assertTrue(workloads.stream().anyMatch(
                    workload -> workload.contains("Worker-2")
                            && workload.contains("4 tasks")
                            && workload.contains("Available")
            ));

            assertTrue(master.getExecutionTimeNanos() > 0);

        } finally {
            master.shutdownWorkers();
            openServer1.close();
            openServer2.close();
        }
    }
}
