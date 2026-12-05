
package com.networkscanner.distributed;

import com.networkscanner.model.ScanTask;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class DistributedMaster {

    private static class WorkerConnection {

        private final String workerId;
        private final int port;

        private Process process;
        private Socket socket;
        private PrintWriter output;
        private BufferedReader input;
        private int tasksAssigned;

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

        if (!workers.isEmpty()) {
            throw new IllegalStateException(
                    "Workers have already been started.");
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

                builder.redirectOutput(ProcessBuilder.Redirect.INHERIT);
                builder.redirectError(ProcessBuilder.Redirect.INHERIT);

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
                workers.remove(worker);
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

            if (!worker.process.isAlive()) {
                throw new IOException(
                        worker.workerId + " process stopped unexpectedly.");
            }

            try {

                worker.socket = new Socket(
                        "127.0.0.1",
                        worker.port
                );

                worker.socket.setSoTimeout(15000);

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

        List<List<Integer>> assignedIndexes = new ArrayList<>();

        for (int i = 0; i < workers.size(); i++) {
            assignedIndexes.add(new ArrayList<>());
        }

        String[] orderedResults = new String[tasks.size()];

        long startTime = System.nanoTime();

        try {

            for (int i = 0; i < tasks.size(); i++) {

                int workerIndex = i % workers.size();

                WorkerConnection worker = workers.get(workerIndex);

                if (!worker.process.isAlive()) {
                    throw new IOException(
                            worker.workerId + " is not running.");
                }

                if (worker.socket == null || worker.socket.isClosed()) {
                    throw new IOException(
                            worker.workerId + " connection is unavailable.");
                }

                ScanTask task = tasks.get(i);

                String message =
                        task.getTargetHost() + "|"
                        + task.getPort() + "|"
                        + task.getTimeoutMillis();

                worker.output.println(message);

                if (worker.output.checkError()) {
                    throw new IOException(
                            "Failed to send task to " + worker.workerId);
                }

                assignedIndexes.get(workerIndex).add(i);
                worker.tasksAssigned++;
            }

            System.out.println("\nAll tasks have been distributed.");

            for (int i = 0; i < workers.size(); i++) {

                WorkerConnection worker = workers.get(i);

                for (int resultIndex : assignedIndexes.get(i)) {

                    String response = worker.input.readLine();

                    if (response == null) {
                        throw new IOException(
                                worker.workerId + " disconnected.");
                    }

                    if (response.startsWith("ERROR|")) {
                        throw new IOException(
                                worker.workerId + " reported: " + response);
                    }

                    orderedResults[resultIndex] = response;

                    System.out.println(
                            worker.workerId + " completed task "
                            + (resultIndex + 1)
                    );
                }
            }

            return new ArrayList<>(Arrays.asList(orderedResults));

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Distributed task execution failed: "
                    + e.getMessage(), e);

        } finally {

            executionTimeNanos = System.nanoTime() - startTime;
        }
    }

    public List<String> getWorkerWorkloads() {

        List<String> workloads = new ArrayList<>();

        for (WorkerConnection worker : workers) {

            workloads.add(
                    worker.workerId + ": "
                    + worker.tasksAssigned + " tasks"
            );
        }

        return workloads;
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

            try {

                if (!worker.process.waitFor(
                        2, TimeUnit.SECONDS)) {

                    worker.process.destroy();

                    if (!worker.process.waitFor(
                            2, TimeUnit.SECONDS)) {

                        worker.process.destroyForcibly();
                    }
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
