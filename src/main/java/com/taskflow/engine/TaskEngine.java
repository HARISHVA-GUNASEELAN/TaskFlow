package com.taskflow.engine;

import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.monitor.ExecutionMetrics;
import com.taskflow.util.FailureSimulator;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;

public class TaskEngine {

    private final ThreadPoolManager threadPool;

    private final ExecutionMetrics metrics =
            new ExecutionMetrics();

    private final FailureSimulator failureSimulator =
            new FailureSimulator();

    private static final long RETRY_DELAY = 1000;

    public TaskEngine(int poolSize) {
        this.threadPool = new ThreadPoolManager(poolSize);
    }

    public void executeTask(Task task) {

        synchronized (task) {

            TaskStatus status = task.getStatus();

            if (status != TaskStatus.PENDING) {
                return;
            }

            task.markStart();
            task.setStatus(TaskStatus.RUNNING);
        }

        while (true) {

            task.setStatus(TaskStatus.RUNNING);

            metrics.recordAttempt();

            System.out.println(
                "Executing: " + task.getName()
                + " | Attempt: "
                + (task.getRetryCount() + 1)
                + " | Thread: "
                + Thread.currentThread().getName()
            );

            try {

                Thread.sleep(task.getDuration());

                if (failureSimulator.shouldFail(
                        task.getId())) {

                    throw new IllegalStateException(
                        "Simulated task failure"
                    );
                }

                task.markEnd();
                task.setStatus(TaskStatus.COMPLETED);

                metrics.recordCompleted();

                System.out.println(
                    "Completed: " + task.getName()
                    + " | Execution time: "
                    + task.getExecutionTime() + " ms"
                );

                return;

            } catch (InterruptedException e) {

                cancelTask(task);

                Thread.currentThread().interrupt();

                return;

            } catch (Exception e) {

                System.out.println(
                    "Attempt failed: " + task.getName()
                    + " | " + e.getMessage()
                );

                if (task.getRetryCount()
                        < task.getMaxRetries()) {

                    task.incrementRetryCount();

                    task.setStatus(TaskStatus.RETRYING);

                    metrics.recordRetry();

                    System.out.println(
                        "Retrying: " + task.getName()
                        + " | Retry "
                        + task.getRetryCount()
                        + "/" + task.getMaxRetries()
                    );

                    try {

                        Thread.sleep(RETRY_DELAY);

                    } catch (InterruptedException ex) {

                        cancelTask(task);

                        Thread.currentThread().interrupt();

                        return;
                    }

                } else {

                    task.markEnd();

                    task.setStatus(TaskStatus.FAILED);

                    metrics.recordFailed();

                    System.out.println(
                        "Permanently failed: "
                        + task.getName()
                    );

                    return;
                }
            }
        }
    }

    private void cancelTask(Task task) {

        task.markEnd();

        task.setStatus(TaskStatus.CANCELLED);

        metrics.recordCancelled();

        System.out.println(
            "Cancelled: " + task.getName()
        );
    }

    public Future<?> submitTask(Task task) {

        return threadPool.submitTask(
            () -> executeTask(task),
            task.getPriority()
        );
    }

    public Future<?> submitTask(
            Task task, Runnable onCompletion) {

        return threadPool.submitTask(
            () -> {
                try {
                    executeTask(task);
                } finally {
                    onCompletion.run();
                }
            },
            task.getPriority()
        );
    }

    public void executeAll(List<Task> tasks) {

        List<Future<?>> futures = new ArrayList<>();

        for (Task task : tasks) {
            futures.add(submitTask(task));
        }

        for (Future<?> future : futures) {

            try {

                future.get();

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                return;

            } catch (ExecutionException e) {

                System.err.println(
                    "Execution error: " + e.getCause()
                );
            }
        }
    }

    public ExecutionMetrics getMetrics() {
        return metrics;
    }

    public FailureSimulator getFailureSimulator() {
        return failureSimulator;
    }

    public int getPoolSize() {
        return threadPool.getPoolSize();
    }

    public int getActiveThreadCount() {
        return threadPool.getActiveThreadCount();
    }

    public int getPendingTaskCount() {
        return threadPool.getPendingTaskCount();
    }

    public long getCompletedTaskCount() {
        return threadPool.getCompletedTaskCount();
    }

    public void shutdown() {
        threadPool.shutdown();
    }
}
