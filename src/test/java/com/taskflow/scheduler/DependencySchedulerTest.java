package com.taskflow.scheduler;

import com.taskflow.engine.TaskEngine;
import com.taskflow.model.Task;
import com.taskflow.model.TaskPriority;
import com.taskflow.model.TaskStatus;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Timeout;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
class DependencySchedulerTest {

    private TaskEngine engine;

    private DependencyScheduler scheduler;

    @BeforeEach
    void setUp() {

        engine = new TaskEngine(3);

        scheduler = new DependencyScheduler(engine);
    }

    @AfterEach
    void tearDown() {

        engine.shutdown();
    }

    private Task createTask(
            String id,
            List<String> dependencies) {

        return new Task(
            id,
            "Task " + id,
            TaskPriority.HIGH,
            100,
            dependencies,
            0
        );
    }

    @Test
    void shouldExecuteDependentTasks()
            throws InterruptedException {

        Task first = createTask(
            "T001", List.of()
        );

        Task second = createTask(
            "T002", List.of("T001")
        );

        scheduler.execute(
            List.of(second, first)
        );

        assertEquals(
            TaskStatus.COMPLETED,
            first.getStatus()
        );

        assertEquals(
            TaskStatus.COMPLETED,
            second.getStatus()
        );

        assertEquals(
            2, engine.getMetrics().getCompleted()
        );
    }

    @Test
    void shouldCancelTaskWhenDependencyFails()
            throws InterruptedException {

        Task first = createTask(
            "T001", List.of()
        );

        Task second = createTask(
            "T002", List.of("T001")
        );

        engine.getFailureSimulator()
            .configureFailure("T001", 1);

        scheduler.execute(
            List.of(first, second)
        );

        assertEquals(
            TaskStatus.FAILED,
            first.getStatus()
        );

        assertEquals(
            TaskStatus.CANCELLED,
            second.getStatus()
        );

        assertEquals(
            1, engine.getMetrics().getAttempts()
        );

        assertEquals(
            1, engine.getMetrics().getCancelled()
        );
    }

    @Test
    void shouldCancelEntireDependencyChain()
            throws InterruptedException {

        Task first = createTask(
            "T001", List.of()
        );

        Task second = createTask(
            "T002", List.of("T001")
        );

        Task third = createTask(
            "T003", List.of("T002")
        );

        engine.getFailureSimulator()
            .configureFailure("T001", 1);

        scheduler.execute(
            List.of(first, second, third)
        );

        assertEquals(
            TaskStatus.FAILED,
            first.getStatus()
        );

        assertEquals(
            TaskStatus.CANCELLED,
            second.getStatus()
        );

        assertEquals(
            TaskStatus.CANCELLED,
            third.getStatus()
        );

        assertEquals(
            2, engine.getMetrics().getCancelled()
        );
    }
}
