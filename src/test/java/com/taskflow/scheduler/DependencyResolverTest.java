package com.taskflow.scheduler;

import com.taskflow.model.Task;
import com.taskflow.model.TaskPriority;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DependencyResolverTest {

    private final DependencyResolver resolver =
        new DependencyResolver();

    private Task createTask(
            String id,
            List<String> dependencies) {

        return new Task(
            id,
            "Task " + id,
            TaskPriority.MEDIUM,
            100,
            dependencies,
            0
        );
    }

    @Test
    void shouldAcceptValidDependencies() {

        Task first = createTask(
            "T001", List.of()
        );

        Task second = createTask(
            "T002", List.of("T001")
        );

        Task third = createTask(
            "T003", List.of("T002")
        );

        assertDoesNotThrow(
            () -> resolver.validate(
                List.of(first, second, third)
            )
        );
    }

    @Test
    void shouldRejectMissingDependency() {

        Task task = createTask(
            "T001", List.of("T999")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> resolver.validate(List.of(task))
        );
    }

    @Test
    void shouldRejectCircularDependency() {

        Task first = createTask(
            "T001", List.of("T002")
        );

        Task second = createTask(
            "T002", List.of("T001")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> resolver.validate(
                List.of(first, second)
            )
        );
    }

    @Test
    void shouldRejectSelfDependency() {

        Task task = createTask(
            "T001", List.of("T001")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> resolver.validate(List.of(task))
        );
    }

    @Test
    void shouldRejectDuplicateTaskIds() {

        Task first = createTask(
            "T001", List.of()
        );

        Task second = createTask(
            "T001", List.of()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> resolver.validate(
                List.of(first, second)
            )
        );
    }
}
