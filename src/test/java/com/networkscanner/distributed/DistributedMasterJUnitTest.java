
package com.networkscanner.distributed;

import com.networkscanner.model.ScanTask;
import org.junit.jupiter.api.Test;

import java.net.ServerSocket;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DistributedMasterJUnitTest {

    @Test
    void shouldDistributeTasksAcrossWorkersAndCollectResults()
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

            List<String> results = master.distributeTasks(tasks);

            assertEquals(4, results.size());

            assertTrue(results.get(0).contains("|OPEN|"));
            assertTrue(results.get(1).contains("|CLOSED|"));
            assertTrue(results.get(2).contains("|OPEN|"));
            assertTrue(results.get(3).contains("|CLOSED|"));

            assertTrue(master.getExecutionTimeNanos() > 0);
            assertTrue(master.getExecutionTimeMillis() > 0);

            List<String> workloads = master.getWorkerWorkloads();

            assertEquals(2, workloads.size());

            assertTrue(
                    workloads.stream().anyMatch(
                            workload -> workload.contains("Worker-1")
                                    && workload.contains("2 tasks")
                                    && workload.contains("Available")
                    )
            );

            assertTrue(
                    workloads.stream().anyMatch(
                            workload -> workload.contains("Worker-2")
                                    && workload.contains("2 tasks")
                                    && workload.contains("Available")
                    )
            );

        } finally {

            master.shutdownWorkers();

            openServer1.close();
            openServer2.close();
        }

        assertTrue(master.getWorkerWorkloads().isEmpty());
    }

    @Test
    void shouldRejectInvalidWorkerCount() {

        DistributedMaster master = new DistributedMaster();

        assertThrows(
                IllegalArgumentException.class,
                () -> master.startWorkers(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> master.startWorkers(17)
        );
    }

    @Test
    void shouldRejectNullTaskList() throws Exception {

        DistributedMaster master = new DistributedMaster();

        try {

            master.startWorkers(1);

            assertThrows(
                    IllegalArgumentException.class,
                    () -> master.distributeTasks(null)
            );

        } finally {

            master.shutdownWorkers();
        }
    }

    @Test
    void shouldRejectEmptyTaskList() throws Exception {

        DistributedMaster master = new DistributedMaster();

        try {

            master.startWorkers(1);

            assertThrows(
                    IllegalArgumentException.class,
                    () -> master.distributeTasks(List.of())
            );

        } finally {

            master.shutdownWorkers();
        }
    }

    @Test
    void shouldRejectTasksWhenNoWorkersAreStarted() {

        DistributedMaster master = new DistributedMaster();

        assertThrows(
                IllegalStateException.class,
                () -> master.distributeTasks(
                        List.of(
                                new ScanTask("127.0.0.1", 80, 1000)
                        )
                )
        );
    }
}
