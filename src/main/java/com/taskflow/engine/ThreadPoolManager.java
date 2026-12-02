package com.taskflow.engine;

import com.taskflow.model.TaskPriority;
import com.taskflow.scheduler.PriorityTask;

import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.TimeUnit;

public class ThreadPoolManager {

    private final ThreadPoolExecutor executor;
    private final int poolSize;

    public ThreadPoolManager(int poolSize) {

        if (poolSize <= 0) {
            throw new IllegalArgumentException(
                "Thread pool size must be positive"
            );
        }

        this.poolSize = poolSize;

        this.executor = new ThreadPoolExecutor(
            poolSize,
            poolSize,
            0L,
            TimeUnit.MILLISECONDS,
            new PriorityBlockingQueue<Runnable>()
        );

        executor.prestartAllCoreThreads();
    }

    public Future<?> submitTask(
            Runnable task, TaskPriority priority) {

        PriorityTask priorityTask =
                new PriorityTask(task, priority);

        executor.execute(priorityTask);

        return priorityTask;
    }

    public int getPoolSize() {
        return poolSize;
    }

    public int getActiveThreadCount() {
        return executor.getActiveCount();
    }

    public int getPendingTaskCount() {
        return executor.getQueue().size();
    }

    public long getCompletedTaskCount() {
        return executor.getCompletedTaskCount();
    }

    public boolean isShutdown() {
        return executor.isShutdown();
    }

    public void shutdown() {

        executor.shutdown();

        try {

            if (!executor.awaitTermination(
                    60, TimeUnit.SECONDS)) {

                executor.shutdownNow().forEach(task -> {
                    if (task instanceof Future<?> future) {
                        future.cancel(false);
                    }
                });
            }

        } catch (InterruptedException e) {

            executor.shutdownNow().forEach(task -> {
                if (task instanceof Future<?> future) {
                    future.cancel(false);
                }
            });

            Thread.currentThread().interrupt();
        }
    }
}
