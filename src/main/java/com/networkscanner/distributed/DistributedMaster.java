
package com.networkscanner.distributed;

import com.networkscanner.model.ScanTask;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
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
        private boolean available = true;

        WorkerConnection(String workerId, int port) {
            this.workerId = workerId;
            this.port = port;
        }
    }

    private final List<WorkerConnection> workers = new ArrayList<>();

    private long executionTimeNanos;

    private String getWorkerClassPath() {

        try {
            return Path.of(
                    WorkerServer.class
                            .getProtectionDomain()
                            .getCodeSource()
                            .getLocation()
                            .toURI()
            ).toString();

        } catch (URISyntaxException e) {
            throw new IllegalStateException(
                    "Could not determine worker classpath.", e
            );
        }
    }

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
                        getWorkerClassPath(),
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

            } catch (IOException | RuntimeException e) {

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

                worker.available = true;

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

        String[] orderedResults = new String[tasks.size()];

        long startTime = System.nanoTime();

        ExecutorService executor =
                Executors.newFixedThreadPool(workers.size());

        try {

            List<Callable<String>> jobs = new ArrayList<>();

            for (int i = 0; i < tasks.size(); i++) {

                final int taskIndex = i;
                final ScanTask task = tasks.get(i);

                jobs.add(() -> executeWithFailover(task, taskIndex));
            }

            List<Future<String>> futures = executor.invokeAll(jobs);

            for (int i = 0; i < futures.size(); i++) {
                orderedResults[i] = futures.get(i).get();
            }

            return new ArrayList<>(Arrays.asList(orderedResults));

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Distributed scanning was interrupted.", e);

        } catch (ExecutionException e) {

            throw new IllegalStateException(
                    "Distributed task execution failed: "
                    + e.getCause().getMessage(), e.getCause());

        } finally {

            executor.shutdownNow();
            executionTimeNanos = System.nanoTime() - startTime;
        }
    }

    private String executeWithFailover(ScanTask task, int taskIndex)
            throws IOException {

        IOException lastError = null;

        int workerCount = workers.size();

        for (int attempt = 0; attempt < workerCount; attempt++) {

            int workerIndex = (taskIndex + attempt) % workerCount;

            WorkerConnection worker = workers.get(workerIndex);

            try {

                String result = executeOnWorker(worker, task);

                System.out.println(
                        worker.workerId + " completed task "
                        + (taskIndex + 1)
                );

                return result;

            } catch (IOException e) {

                lastError = e;

                System.out.println(
                        worker.workerId + " failed. Trying another worker."
                );

                markWorkerUnavailable(worker);
            }
        }

        throw new IOException(
                "Task " + (taskIndex + 1)
                + " could not be completed by any worker.",
                lastError
        );
    }

    private String executeOnWorker(
            WorkerConnection worker,
            ScanTask task) throws IOException {

        synchronized (worker) {

            if (!worker.available
                    || worker.process == null
                    || !worker.process.isAlive()
                    || worker.socket == null
                    || worker.socket.isClosed()) {

                throw new IOException(
                        worker.workerId + " is unavailable.");
            }

            String message =
                    task.getTargetHost() + "|"
                    + task.getPort() + "|"
                    + task.getTimeoutMillis();

            worker.output.println(message);

            if (worker.output.checkError()) {
                throw new IOException(
                        "Could not send task to " + worker.workerId);
            }

            String response = worker.input.readLine();

            if (response == null || response.startsWith("ERROR|")) {
                throw new IOException(
                        "Invalid response from " + worker.workerId);
            }

            worker.tasksAssigned++;

            return response;
        }
    }

    private void markWorkerUnavailable(WorkerConnection worker) {

        worker.available = false;

        try {

            if (worker.socket != null) {
                worker.socket.close();
            }

        } catch (IOException e) {

            System.out.println(
                    "Error closing connection to " + worker.workerId
            );
        }

        if (worker.process != null && worker.process.isAlive()) {
            worker.process.destroyForcibly();
        }
    }

    public void stopWorkerById(String workerId) {

        for (WorkerConnection worker : workers) {

            if (worker.workerId.equals(workerId)) {

                stopWorker(worker);

                System.out.println(
                        workerId + " was stopped manually."
                );

                return;
            }
        }

        throw new IllegalArgumentException(
                "Worker not found: " + workerId);
    }

    public List<String> getWorkerWorkloads() {

        List<String> workloads = new ArrayList<>();

        for (WorkerConnection worker : workers) {

            workloads.add(
                    worker.workerId + ": "
                    + worker.tasksAssigned + " tasks, "
                    + (worker.available ? "Available" : "Unavailable")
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

        worker.available = false;

        try {

            if (worker.output != null && worker.socket != null
                    && !worker.socket.isClosed()) {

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

                if (!worker.process.waitFor(2, TimeUnit.SECONDS)) {

                    worker.process.destroy();

                    if (!worker.process.waitFor(2, TimeUnit.SECONDS)) {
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
