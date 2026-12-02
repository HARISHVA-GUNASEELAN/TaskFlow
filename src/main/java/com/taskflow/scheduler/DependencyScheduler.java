package com.taskflow.scheduler;

import com.taskflow.engine.TaskEngine;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;

import java.util.*;
import java.util.concurrent.*;

public class DependencyScheduler {

    private final TaskEngine engine;

    private final DependencyResolver resolver =
            new DependencyResolver();

    public DependencyScheduler(TaskEngine engine) {
        this.engine = engine;
    }

    public void execute(List<Task> tasks)
            throws InterruptedException {

        resolver.validate(tasks);

        Map<String, Task> taskMap = new HashMap<>();

        Map<String, CompletableFuture<Void>> futures =
                new HashMap<>();

        for (Task task : tasks) {

            taskMap.put(task.getId(), task);

            task.setStatus(TaskStatus.WAITING);
        }

        for (Task task : tasks) {

            scheduleTask(task, taskMap, futures);
        }

        CompletableFuture<Void> allTasks =
            CompletableFuture.allOf(
                futures.values().toArray(
                    new CompletableFuture<?>[0]
                )
            );

        try {

            allTasks.get();

        } catch (ExecutionException e) {

            System.err.println(
                "Scheduling error: " + e.getCause()
            );
        }
    }

    private CompletableFuture<Void> scheduleTask(
            Task task,
            Map<String, Task> taskMap,
            Map<String, CompletableFuture<Void>> futures) {

        if (futures.containsKey(task.getId())) {
            return futures.get(task.getId());
        }

        List<CompletableFuture<Void>> dependencies =
                new ArrayList<>();

        for (String dependencyId :
                task.getDependencies()) {

            Task dependency = taskMap.get(dependencyId);

            dependencies.add(
                scheduleTask(dependency, taskMap, futures)
            );
        }

        CompletableFuture<Void> ready =
            CompletableFuture.allOf(
                dependencies.toArray(
                    new CompletableFuture<?>[0]
                )
            );

        CompletableFuture<Void> completion =
            ready.thenCompose(ignored -> {

                // Verify prerequisite task status
                for (String dependencyId :
                        task.getDependencies()) {

                    Task dependency =
                            taskMap.get(dependencyId);

                    if (dependency.getStatus()
                            != TaskStatus.COMPLETED) {

                        task.setStatus(TaskStatus.CANCELLED);

                        engine.getMetrics().recordCancelled();

                        System.out.println(
                            "Skipped: " + task.getName()
                            + " | Dependency failed"
                        );

                        return CompletableFuture
                                .completedFuture(null);
                    }
                }

                task.setStatus(TaskStatus.PENDING);

                CompletableFuture<Void> result =
                        new CompletableFuture<>();

                try {

                    engine.submitTask(task, () -> {
                        result.complete(null);
                    });

                } catch (RuntimeException e) {

                    task.setStatus(TaskStatus.FAILED);

                    engine.getMetrics().recordFailed();

                    result.complete(null);
                }

                return result;
            });

        futures.put(task.getId(), completion);

        return completion;
    }
}
