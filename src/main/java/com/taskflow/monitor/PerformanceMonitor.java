package com.taskflow.monitor;

import com.taskflow.model.Task;

import java.util.List;
import java.util.ArrayList;

public class PerformanceMonitor {

    private long startTime;
    private long endTime;
    private long lastSampleTime;

    private int poolSize;
    private int previousActiveWorkers;

    private double occupiedWorkerNanos;

    private boolean running;

    private final List<Integer> workerHistory =
            new ArrayList<>();

    public void start(int poolSize) {

        this.poolSize = poolSize;

        startTime = System.nanoTime();

        endTime = 0;

        lastSampleTime = startTime;

        previousActiveWorkers = 0;

        occupiedWorkerNanos = 0;

        workerHistory.clear();

        running = true;
    }

    public void sample(int activeWorkers) {

        if (!running) {
            return;
        }

        long now = System.nanoTime();

        occupiedWorkerNanos +=
            (now - lastSampleTime)
            * (double) previousActiveWorkers;

        lastSampleTime = now;

        previousActiveWorkers = activeWorkers;

        workerHistory.add(activeWorkers);
    }

    public void stop() {

        if (!running) {
            return;
        }

        sample(0);

        endTime = lastSampleTime;

        running = false;
    }

    public double getElapsedSeconds() {

        if (startTime == 0) {
            return 0;
        }

        long current = running
            ? System.nanoTime()
            : endTime;

        return (current - startTime)
                / 1_000_000_000.0;
    }

    public double getSequentialSeconds(
            List<Task> tasks) {

        return tasks.stream()
            .mapToLong(Task::getExecutionTime)
            .sum() / 1000.0;
    }

    public double getSpeedup(List<Task> tasks) {

        double elapsed = getElapsedSeconds();

        return elapsed > 0
            ? getSequentialSeconds(tasks) / elapsed
            : 0;
    }

    public double getThroughput(int completed) {

        double elapsed = getElapsedSeconds();

        return elapsed > 0
            ? completed / elapsed
            : 0;
    }

    public double getUtilization() {

        double elapsedNanos =
            getElapsedSeconds() * 1_000_000_000.0;

        if (elapsedNanos <= 0 || poolSize <= 0) {
            return 0;
        }

        double utilization =
            occupiedWorkerNanos
            / (poolSize * elapsedNanos)
            * 100;

        return Math.min(100, utilization);
    }

    public double getSuccessRate(
            int completed, int total) {

        return total > 0
            ? completed * 100.0 / total
            : 0;
    }

    public double getAverageExecutionTime(
            List<Task> tasks) {

        return tasks.stream()
            .mapToLong(Task::getExecutionTime)
            .filter(time -> time > 0)
            .average()
            .orElse(0);
    }

    public List<Integer> getWorkerHistory() {

        return List.copyOf(workerHistory);
    }

    public int getPoolSize() {
        return poolSize;
    }
}
