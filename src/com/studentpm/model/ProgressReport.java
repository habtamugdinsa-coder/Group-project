package com.studentpm.model;

import java.util.EnumMap;
import java.util.Map;
import java.util.OptionalDouble;

/** Summary of task completion for one project. */
public final class ProgressReport {
    private final int totalTasks;
    private final Map<TaskStatus, Integer> statusCounts;

    public ProgressReport(Project project) {
        totalTasks = project.getTasks().size();
        statusCounts = new EnumMap<>(TaskStatus.class);
        for (TaskStatus status : TaskStatus.values()) statusCounts.put(status, 0);
        for (Task task : project.getTasks()) {
            statusCounts.compute(task.getStatus(), (status, count) -> count + 1);
        }
    }

    public int getTotalTasks() { return totalTasks; }
    public int getCount(TaskStatus status) { return statusCounts.get(status); }

    public OptionalDouble getCompletionPercentage() {
        if (totalTasks == 0) return OptionalDouble.empty();
        return OptionalDouble.of(100.0 * getCount(TaskStatus.COMPLETED) / totalTasks);
    }
}
