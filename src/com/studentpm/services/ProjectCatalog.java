package com.studentpm.services;

import com.studentpm.model.Project;
import com.studentpm.model.Team;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Project create, update, delete, search, listing, and persistence operations. */
public class ProjectCatalog {
    private final List<Project> projects = new ArrayList<>();
    private final ProjectRepository repository;

    public ProjectCatalog() {
        this(new ProjectRepository());
    }

    public ProjectCatalog(ProjectRepository repository) {
        this.repository = repository;
        projects.addAll(repository.load());
    }

    public Project create(String id, String title, String description, Team team, LocalDate deadline) {
        if (findById(id).isPresent()) throw new IllegalArgumentException("Project ID already exists: " + id);
        Project project = new Project(id, title, description, team, deadline);
        projects.add(project);
        try {
            repository.save(projects);
        } catch (RuntimeException error) {
            projects.remove(project);
            throw error;
        }
        return project;
    }

    public Project update(String id, String title, String description, Team team, LocalDate deadline) {
        Project project = requireProject(id);
        String oldTitle = project.getTitle();
        String oldDescription = project.getDescription();
        Team oldTeam = copyTeam(project.getTeam());
        LocalDate oldDeadline = project.getDeadline();
        project.updateDetails(title, description, team, deadline);
        try {
            repository.save(projects);
        } catch (RuntimeException error) {
            project.updateDetails(oldTitle, oldDescription, oldTeam, oldDeadline);
            throw error;
        }
        return project;
    }

    public boolean delete(String id) {
        Optional<Project> existing = findById(id);
        if (existing.isEmpty()) return false;
        Project removed = existing.get();
        projects.remove(removed);
        try {
            repository.save(projects);
        } catch (RuntimeException error) {
            projects.add(removed);
            throw error;
        }
        return true;
    }

    public Optional<Project> findById(String id) {
        if (id == null) return Optional.empty();
        return projects.stream().filter(project -> project.getId().equals(id.trim())).findFirst();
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

    private static Team copyTeam(Team team) {
        if (team == null) return null;
        Team copy = new Team(team.getName());
        for (String member : team.getMembers()) copy.addMember(member);
        return copy;
    }
}
