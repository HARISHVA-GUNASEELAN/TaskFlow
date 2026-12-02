package com.taskflow.monitor;

import java.util.concurrent.atomic.AtomicInteger;

public class ExecutionMetrics {

    private final AtomicInteger completed =
            new AtomicInteger(0);

    private final AtomicInteger failed =
            new AtomicInteger(0);

    private final AtomicInteger retried =
            new AtomicInteger(0);

    private final AtomicInteger cancelled =
            new AtomicInteger(0);

    private final AtomicInteger attempts =
            new AtomicInteger(0);

    public void recordCompleted() {
        completed.incrementAndGet();
    }

    public void recordFailed() {
        failed.incrementAndGet();
    }

    public void recordRetry() {
        retried.incrementAndGet();
    }

    public void recordCancelled() {
        cancelled.incrementAndGet();
    }

    public void recordAttempt() {
        attempts.incrementAndGet();
    }

    public int getCompleted() {
        return completed.get();
    }

    public int getFailed() {
        return failed.get();
    }

    public int getRetried() {
        return retried.get();
    }

    public int getCancelled() {
        return cancelled.get();
    }

    public int getAttempts() {
        return attempts.get();
    }
}
