package com.studentpm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Represents an academic project and the team responsible for it. */
public class Project {
    private final String id;
    private String title;
    private String description;
    private Team team;
    private Deadline deadline;
    private final List<Task> tasks = new ArrayList<>();

    public Project(String id, String title, String description, Team team, Deadline deadline) {
        this.id = requireText(id, "Project ID");
        updateDetails(title, description, team, deadline);
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Team getTeam() { return team; }
    public Deadline getDeadline() { return deadline; }
    public List<Task> getTasks() { return Collections.unmodifiableList(tasks); }

    public void addTask(Task task) {
        Objects.requireNonNull(task, "Task is required.");
        if (!id.equals(task.getProjectId())) {
            throw new IllegalArgumentException("Task belongs to a different project.");
        }
        if (tasks.stream().anyMatch(existing -> existing.getId().equals(task.getId()))) {
            throw new IllegalArgumentException("Task ID already exists: " + task.getId());
        }
        tasks.add(task);
    }

    public void replaceTask(Task replacement) {
        if (replacement == null || !id.equals(replacement.getProjectId())) {
            throw new IllegalArgumentException("Replacement task must belong to this project.");
        }
        for (int index = 0; index < tasks.size(); index++) {
            if (tasks.get(index).getId().equals(replacement.getId())) {
                tasks.set(index, replacement);
                return;
            }
        }
        throw new IllegalArgumentException("Task not found: " + replacement.getId());
    }

    public boolean removeTask(String taskId) {
        return taskId != null && tasks.removeIf(task -> task.getId().equals(taskId.trim()));
    }

    public void updateDetails(String title, String description, Team team, Deadline deadline) {
        this.title = requireText(title, "Project title");
        this.description = description == null ? "" : description.trim();
        this.team = team;
        this.deadline = deadline;
    }

    public void setTeam(Team team) { this.team = team; }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }

    @Override public boolean equals(Object other) {
        return other instanceof Project project && id.equals(project.id);
    }
    @Override public int hashCode() { return Objects.hash(id); }
    @Override public String toString() { return title + " (" + id + ")"; }
}
