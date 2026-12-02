package com.taskflow.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FailureSimulator {

    private final Map<String, Integer> failures =
            new ConcurrentHashMap<>();

    public void configureFailure(
            String taskId, int failureCount) {

        if (failureCount < 0) {
            throw new IllegalArgumentException(
                "Failure count cannot be negative"
            );
        }

        failures.put(taskId, failureCount);
    }

    public boolean shouldFail(String taskId) {

        int[] previous = {0};

        failures.compute(taskId, (id, remaining) -> {

            if (remaining == null || remaining == 0) {
                return 0;
            }

            previous[0] = remaining;

            return remaining - 1;
        });

        return previous[0] > 0;
    }
}
