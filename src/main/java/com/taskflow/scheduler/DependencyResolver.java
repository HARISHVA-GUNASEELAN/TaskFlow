package com.taskflow.scheduler;

import com.taskflow.model.Task;

import java.util.*;

public class DependencyResolver {

    public void validate(List<Task> tasks) {

        Map<String, Task> taskMap = new HashMap<>();

        Map<String, Integer> inDegree = new HashMap<>();

        Map<String, List<String>> graph = new HashMap<>();

        // Register all tasks
        for (Task task : tasks) {

            if (taskMap.putIfAbsent(
                    task.getId(), task) != null) {

                throw new IllegalArgumentException(
                    "Duplicate task ID: " + task.getId()
                );
            }

            inDegree.put(task.getId(), 0);

            graph.put(
                task.getId(), new ArrayList<>()
            );
        }

        // Construct dependency graph
        for (Task task : tasks) {

            for (String dependency :
                    task.getDependencies()) {

                if (!taskMap.containsKey(dependency)) {

                    throw new IllegalArgumentException(
                        "Missing dependency: "
                        + dependency
                        + " for task " + task.getId()
                    );
                }

                graph.get(dependency).add(task.getId());

                inDegree.put(
                    task.getId(),
                    inDegree.get(task.getId()) + 1
                );
            }
        }

        // Kahn's topological sorting algorithm
        Queue<String> queue = new ArrayDeque<>();

        for (String id : inDegree.keySet()) {

            if (inDegree.get(id) == 0) {
                queue.offer(id);
            }
        }

        int processed = 0;

        while (!queue.isEmpty()) {

            String current = queue.poll();

            processed++;

            for (String dependent : graph.get(current)) {

                int remaining =
                    inDegree.get(dependent) - 1;

                inDegree.put(dependent, remaining);

                if (remaining == 0) {
                    queue.offer(dependent);
                }
            }
        }

        if (processed != tasks.size()) {

            throw new IllegalArgumentException(
                "Circular dependency detected!"
            );
        }

        System.out.println(
            "Dependency validation successful."
        );
    }
}
