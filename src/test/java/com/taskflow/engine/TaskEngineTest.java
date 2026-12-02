package com.taskflow.engine;

import com.taskflow.model.Task;
import com.taskflow.model.TaskPriority;
import com.taskflow.model.TaskStatus;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class TaskEngineTest {

    private TaskEngine engine;

    @BeforeEach
    void setUp() {

        engine = new TaskEngine(3);
    }

    @AfterEach
    void tearDown() {

        engine.shutdown();
    }

    private Task createTask(
            String id, int retries) {

        return new Task(
            id,
            "Task " + id,
            TaskPriority.HIGH,
            100,
            List.of(),
            retries
        );
    }

    @Test
    void shouldExecuteTaskSuccessfully()
            throws Exception {

        Task task = createTask("T001", 0);

        engine.submitTask(task)
            .get(5, TimeUnit.SECONDS);

        assertEquals(
            TaskStatus.COMPLETED,
            task.getStatus()
        );

        assertEquals(
            1, engine.getMetrics().getCompleted()
        );
    }

    @Test
    void shouldRetryFailedTask()
            throws Exception {

        Task task = createTask("T001", 2);

        engine.getFailureSimulator()
            .configureFailure("T001", 1);

        engine.submitTask(task)
            .get(5, TimeUnit.SECONDS);

        assertEquals(
            TaskStatus.COMPLETED,
            task.getStatus()
        );

        assertEquals(1, task.getRetryCount());

        assertEquals(
            2, engine.getMetrics().getAttempts()
        );
    }

    @Test
    void shouldFailAfterRetryLimit()
            throws Exception {

        Task task = createTask("T001", 1);

        engine.getFailureSimulator()
            .configureFailure("T001", 5);

        engine.submitTask(task)
            .get(5, TimeUnit.SECONDS);

        assertEquals(
            TaskStatus.FAILED,
            task.getStatus()
        );

        assertEquals(1, task.getRetryCount());

        assertEquals(
            1, engine.getMetrics().getFailed()
        );
    }

    @Test
    void shouldExecuteMultipleTasks() {

        List<Task> tasks = List.of(
            createTask("T001", 0),
            createTask("T002", 0),
            createTask("T003", 0)
        );

        engine.executeAll(tasks);

        assertTrue(
            tasks.stream().allMatch(
                task -> task.getStatus()
                    == TaskStatus.COMPLETED
            )
        );

        assertEquals(
            3, engine.getMetrics().getCompleted()
        );
    }

    @Test
    void shouldSupportConcurrentWorkers()
            throws Exception {

        ThreadPoolManager pool =
            new ThreadPoolManager(3);

        CountDownLatch started =
            new CountDownLatch(3);

        CountDownLatch release =
            new CountDownLatch(1);

        try {

            for (int i = 0; i < 3; i++) {

                pool.submitTask(() -> {

                    started.countDown();

                    try {

                        release.await();

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();
                    }

                }, TaskPriority.HIGH);
            }

            assertTrue(
                started.await(5, TimeUnit.SECONDS),
                "Three workers should run concurrently"
            );

        } finally {

            release.countDown();

            pool.shutdown();
        }
    }
}
