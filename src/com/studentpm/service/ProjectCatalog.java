package com.studentpm.service;

import com.studentpm.model.Project;
import com.studentpm.model.Team;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** In-memory project create, update, delete, search, and listing operations. */
public class ProjectCatalog {
    private final List<Project> projects = new ArrayList<>();

    public Project create(String id, String title, String description, Team team, LocalDate deadline) {
        if (findById(id).isPresent()) throw new IllegalArgumentException("Project ID already exists: " + id);
        Project project = new Project(id, title, description, team, deadline);
        projects.add(project);
        return project;
    }

    public Project update(String id, String title, String description, Team team, LocalDate deadline) {
        Project project = requireProject(id);
        project.updateDetails(title, description, team, deadline);
        return project;
    }

    public boolean delete(String id) {
        if (id == null || id.isBlank()) return false;
        String target = id.trim();
        return projects.removeIf(project -> project.getId().equalsIgnoreCase(target));
    }

    public Optional<Project> findById(String id) {
        if (id == null || id.isBlank()) return Optional.empty();
        String target = id.trim();
        return projects.stream().filter(project -> project.getId().equalsIgnoreCase(target)).findFirst();
    }

    public List<Project> search(String query) {
        if (query == null || query.isBlank()) return listAll();
        String needle = query.trim().toLowerCase(Locale.ROOT);
        return projects.stream()
                .filter(p -> p.getTitle().toLowerCase(Locale.ROOT).contains(needle)
                        || p.getDescription().toLowerCase(Locale.ROOT).contains(needle)
                        || p.getId().toLowerCase(Locale.ROOT).contains(needle))
                .sorted(Comparator.comparing(Project::getTitle, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<Project> listAll() {
        return projects.stream()
                .sorted(Comparator.comparing(Project::getTitle, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private Project requireProject(String id) {
        return findById(id).orElseThrow(() -> new IllegalArgumentException("Project not found: " + id));
    }
}
