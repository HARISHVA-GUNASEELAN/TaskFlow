package com.taskflow.scheduler;

import com.taskflow.model.TaskPriority;

import org.junit.jupiter.api.Test;

import java.util.concurrent.PriorityBlockingQueue;

import static org.junit.jupiter.api.Assertions.*;

class PriorityTaskTest {

    @Test
    void shouldPrioritizeHighOverLow() {

        PriorityTask high = new PriorityTask(
            () -> {},
            TaskPriority.HIGH
        );

        PriorityTask low = new PriorityTask(
            () -> {},
            TaskPriority.LOW
        );

        assertTrue(high.compareTo(low) < 0);
    }

    @Test
    void shouldMaintainCorrectPriorityOrder() {

        PriorityBlockingQueue<PriorityTask> queue =
            new PriorityBlockingQueue<>();

        PriorityTask low = new PriorityTask(
            () -> {}, TaskPriority.LOW
        );

        PriorityTask medium = new PriorityTask(
            () -> {}, TaskPriority.MEDIUM
        );

        PriorityTask high = new PriorityTask(
            () -> {}, TaskPriority.HIGH
        );

        queue.add(low);
        queue.add(medium);
        queue.add(high);

        assertSame(high, queue.poll());
        assertSame(medium, queue.poll());
        assertSame(low, queue.poll());
    }

    @Test
    void shouldMaintainFIFOForEqualPriority() {

        PriorityBlockingQueue<PriorityTask> queue =
            new PriorityBlockingQueue<>();

        PriorityTask first = new PriorityTask(
            () -> {}, TaskPriority.HIGH
        );

        PriorityTask second = new PriorityTask(
            () -> {}, TaskPriority.HIGH
        );

        PriorityTask third = new PriorityTask(
            () -> {}, TaskPriority.HIGH
        );

        queue.add(third);
        queue.add(first);
        queue.add(second);

        assertSame(first, queue.poll());
        assertSame(second, queue.poll());
        assertSame(third, queue.poll());
    }
}
