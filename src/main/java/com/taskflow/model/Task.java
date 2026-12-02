package com.taskflow.model;

import java.util.List;
import java.util.Objects;

public class Task {

    private final String id;
    private final String name;
    private final TaskPriority priority;
    private final long duration;
    private final List<String> dependencies;
    private final int maxRetries;

    private volatile TaskStatus status = TaskStatus.PENDING;
    private volatile int retryCount = 0;
    private volatile long startTime;
    private volatile long endTime;

    public Task(String id, String name,
                TaskPriority priority, long duration,
                List<String> dependencies, int maxRetries) {

        if (duration < 0 || maxRetries < 0) {
            throw new IllegalArgumentException(
                "Duration and retries cannot be negative"
            );
        }

        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.priority = Objects.requireNonNull(priority);
        this.duration = duration;
        this.dependencies = List.copyOf(dependencies);
        this.maxRetries = maxRetries;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public long getDuration() {
        return duration;
    }

    public List<String> getDependencies() {
        return dependencies;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public synchronized void incrementRetryCount() {
        retryCount++;
    }

    public void markStart() {
        startTime = System.nanoTime();
        endTime = 0;
    }

    public void markEnd() {
        endTime = System.nanoTime();
    }

    public long getExecutionTime() {

        if (startTime == 0 || endTime == 0) {
            return 0;
        }

        return (endTime - startTime) / 1_000_000;
    }
}
