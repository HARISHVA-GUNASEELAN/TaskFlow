package com.taskflow.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    private Task createTask() {

        return new Task(
            "T001",
            "Test Task",
            TaskPriority.HIGH,
            1000,
            List.of(),
            2
        );
    }

    @Test
    void shouldCreateTaskCorrectly() {

        Task task = createTask();

        assertEquals("T001", task.getId());
        assertEquals("Test Task", task.getName());
        assertEquals(TaskPriority.HIGH, task.getPriority());
        assertEquals(1000, task.getDuration());
        assertEquals(2, task.getMaxRetries());
    }

    @Test
    void shouldHavePendingStatusInitially() {

        Task task = createTask();

        assertEquals(
            TaskStatus.PENDING,
            task.getStatus()
        );
    }

    @Test
    void shouldUpdateTaskStatus() {

        Task task = createTask();

        task.setStatus(TaskStatus.RUNNING);

        assertEquals(
            TaskStatus.RUNNING,
            task.getStatus()
        );
    }

    @Test
    void shouldIncrementRetryCount() {

        Task task = createTask();

        task.incrementRetryCount();
        task.incrementRetryCount();

        assertEquals(2, task.getRetryCount());
    }

    @Test
    void shouldRejectInvalidInput() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Task(
                "T001",
                "Invalid Task",
                TaskPriority.HIGH,
                -1000,
                List.of(),
                2
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new Task(
                "T002",
                "Invalid Retry",
                TaskPriority.HIGH,
                1000,
                List.of(),
                -1
            )
        );
    }
}
