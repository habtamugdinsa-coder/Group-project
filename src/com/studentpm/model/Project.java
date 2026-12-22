package com.studentpm.model;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

/** Represents an academic project and the team responsible for it. */
public class Project {
    private final String id;
    private String title;
    private String description;
    private Team team;
    private LocalDate deadline;

    public Project(String id, String title, String description, Team team, LocalDate deadline) {
        this.id = requireText(id, "Project ID");
        this.title = requireText(title, "Project title");
        this.description = description == null ? "" : description.trim();
        this.team = team;
        this.deadline = deadline;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Team getTeam() { return team; }
    public LocalDate getDeadline() { return deadline; }

    public void updateDetails(String title, String description, Team team, LocalDate deadline) {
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
        return other instanceof Project project && id.equalsIgnoreCase(project.id);
    }
    @Override public int hashCode() { return Objects.hash(id.toLowerCase(Locale.ROOT)); }
    @Override public String toString() { return title + " (" + id + ")"; }
}
