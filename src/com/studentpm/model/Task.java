package com.studentpm.model;

import java.time.LocalDate;
import java.util.Optional;

/** An assigned task with a priority, status, and required deadline. */
public class Task {
    private final String id;
    private final String projectId;
    private final String title;
    private final Student assignee;
    private final Deadline deadline;
    private final TaskPriority priority;
    private final TaskStatus status;

    public Task(String id, String projectId, String title, Student assignee,
                Deadline deadline, TaskPriority priority, TaskStatus status) {
        this(id, projectId, title, assignee, deadline, priority, status, false);
    }

    private Task(String id, String projectId, String title, Student assignee,
                 Deadline deadline, TaskPriority priority, TaskStatus status,
                 boolean allowUnassigned) {
        this.id = requireText(id, "Task ID");
        this.projectId = requireText(projectId, "Project ID");
        this.title = requireText(title, "Task title");
        if (!allowUnassigned && assignee == null) {
            throw new IllegalArgumentException("Task assignee is required.");
        }
        this.assignee = assignee;
        if (deadline == null) throw new IllegalArgumentException("Task deadline is required.");
        if (priority == null) throw new IllegalArgumentException("Task priority is required.");
        if (status == null) throw new IllegalArgumentException("Task status is required.");
        this.deadline = deadline;
        this.priority = priority;
        this.status = status;
    }

    public static Task restore(String id, String projectId, String title, Student assignee,
                               Deadline deadline, TaskPriority priority, TaskStatus status) {
        return new Task(id, projectId, title, assignee, deadline, priority, status, true);
    }

    public String getId() { return id; }
    public String getProjectId() { return projectId; }
    public String getTitle() { return title; }
    public Optional<Student> getAssignee() { return Optional.ofNullable(assignee); }
    public Deadline getDeadline() { return deadline; }
    public TaskPriority getPriority() { return priority; }
    public TaskStatus getStatus() { return status; }

    public Task withDetails(String title, Student assignee, Deadline deadline,
                            TaskPriority priority, TaskStatus status) {
        return new Task(id, projectId, title, assignee, deadline, priority, status);
    }

    public int getPriorityWeight() {
        return priority.getWeight();
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }
}
