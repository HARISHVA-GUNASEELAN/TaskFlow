package com.taskflow.scheduler;

import com.taskflow.model.TaskPriority;

import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicLong;

public class PriorityTask extends FutureTask<Void>
        implements Comparable<PriorityTask> {

    private static final AtomicLong sequenceGenerator =
            new AtomicLong(0);

    private final TaskPriority priority;
    private final long sequenceNumber;

    public PriorityTask(Runnable runnable,
                        TaskPriority priority) {

        super(runnable, null);

        this.priority = priority;
        this.sequenceNumber =
                sequenceGenerator.getAndIncrement();
    }

    public TaskPriority getPriority() {
        return priority;
    }

    @Override
    public int compareTo(PriorityTask other) {

        int priorityComparison = Integer.compare(
            other.priority.getValue(),
            this.priority.getValue()
        );

        if (priorityComparison != 0) {
            return priorityComparison;
        }

        return Long.compare(
            this.sequenceNumber,
            other.sequenceNumber
        );
    }
}
