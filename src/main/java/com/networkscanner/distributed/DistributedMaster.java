
package com.networkscanner.distributed;

import com.networkscanner.model.ScanResult;
import com.networkscanner.model.ScanTask;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class DistributedMaster {

    private static class WorkerConnection {

        private final String workerId;
        private final int port;
        private Process process;
        private Socket socket;
        private PrintWriter output;
        private BufferedReader input;

        WorkerConnection(String workerId, int port) {
            this.workerId = workerId;
            this.port = port;
        }
    }

    private final List<WorkerConnection> workers = new ArrayList<>();

    private long executionTimeNanos;

    public void startWorkers(int workerCount) {

        if (workerCount < 1 || workerCount > 16) {
            throw new IllegalArgumentException(
                    "Worker count must be between 1 and 16.");
        }

        for (int i = 0; i < workerCount; i++) {

            String workerId = "Worker-" + (i + 1);
            int port = 6000 + i;

            WorkerConnection worker =
                    new WorkerConnection(workerId, port);

            try {

                ProcessBuilder builder = new ProcessBuilder(
                        "java",
                        "-cp",
                        System.getProperty("java.class.path"),
                        WorkerServer.class.getName(),
                        String.valueOf(port),
                        workerId
                );

                builder.redirectErrorStream(true);

                worker.process = builder.start();

                workers.add(worker);

                connectToWorker(worker);

                System.out.println(
                        workerId + " connected successfully."
                );

            } catch (IOException e) {

                System.out.println(
                        "Could not start " + workerId + ": "
                        + e.getMessage()
                );

                stopWorker(worker);
            }
        }

        if (workers.isEmpty()) {
            throw new IllegalStateException(
                    "No workers could be started.");
        }
    }

    private void connectToWorker(WorkerConnection worker)
            throws IOException {

        IOException lastError = null;

        for (int attempt = 0; attempt < 50; attempt++) {

            try {

                worker.socket = new Socket(
                        "127.0.0.1",
                        worker.port
                );

                worker.output = new PrintWriter(
                        worker.socket.getOutputStream(), true);

                worker.input = new BufferedReader(
                        new InputStreamReader(
                                worker.socket.getInputStream()));

                return;

            } catch (IOException e) {

                lastError = e;

                try {
                    Thread.sleep(100);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();

                    throw new IOException(
                            "Interrupted while connecting to worker.",
                            interruptedException
                    );
                }
            }
        }

        throw new IOException(
                "Unable to connect to " + worker.workerId,
                lastError
        );
    }

    public List<String> distributeTasks(List<ScanTask> tasks) {

        if (tasks == null || tasks.isEmpty()) {
            throw new IllegalArgumentException(
                    "Scanning task list cannot be empty.");
        }

        if (workers.isEmpty()) {
            throw new IllegalStateException(
                    "No workers are available.");
        }

        List<String> results = new ArrayList<>();

        long startTime = System.nanoTime();

        try {

            for (int i = 0; i < tasks.size(); i++) {

                WorkerConnection worker =
                        workers.get(i % workers.size());

                ScanTask task = tasks.get(i);

                String message =
                        task.getTargetHost() + "|"
                        + task.getPort() + "|"
                        + task.getTimeoutMillis();

                worker.output.println(message);

                String response = worker.input.readLine();

                if (response == null) {
                    throw new IOException(
                            worker.workerId + " disconnected.");
                }

                results.add(response);

                System.out.println(
                        worker.workerId + " returned: " + response
                );
            }

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Distributed task execution failed.", e);

        } finally {

            executionTimeNanos = System.nanoTime() - startTime;
        }

        return results;
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    public double getExecutionTimeMillis() {
        return executionTimeNanos / 1_000_000.0;
    }

    private void stopWorker(WorkerConnection worker) {

        try {

            if (worker.output != null) {
                worker.output.println("STOP");
            }

            if (worker.socket != null) {
                worker.socket.close();
            }

        } catch (IOException e) {

            System.out.println(
                    "Error closing " + worker.workerId
            );
        }

        if (worker.process != null && worker.process.isAlive()) {
            worker.process.destroy();

            try {
                if (!worker.process.waitFor(2,
                        java.util.concurrent.TimeUnit.SECONDS)) {
                    worker.process.destroyForcibly();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                worker.process.destroyForcibly();
            }
        }
    }

    public void shutdownWorkers() {

        for (WorkerConnection worker : workers) {

            stopWorker(worker);

            System.out.println(
                    worker.workerId + " stopped."
            );
        }

        workers.clear();
    }
}
