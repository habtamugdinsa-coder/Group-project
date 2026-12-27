package com.studentpm.services;

import com.studentpm.model.Deadline;
import com.studentpm.model.IndividualContributionReport;
import com.studentpm.model.ProgressReport;
import com.studentpm.model.Project;
import com.studentpm.model.Student;
import com.studentpm.model.Task;
import com.studentpm.model.TaskPriority;
import com.studentpm.model.TaskStatus;
import com.studentpm.model.Team;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Coordinates project, team, task, persistence, and reporting operations. */
public final class ProjectManager {
    private final List<Project> projects = new ArrayList<>();
    private final ProjectRepository repository;

    public ProjectManager() {
        this(new TextFileProjectRepository());
    }

    public ProjectManager(ProjectRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Project repository is required.");
        projects.addAll(repository.load());
    }

    public List<Project> listProjects() {
        return projects.stream()
                .sorted(Comparator.comparing(Project::getTitle, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Optional<Project> findProject(String id) {
        if (id == null) return Optional.empty();
        return projects.stream().filter(project -> project.getId().equals(id.trim())).findFirst();
    }

    public Project createProject(String id, String title, String description, Deadline deadline) {
        if (findProject(id).isPresent()) {
            throw new IllegalArgumentException("Project ID already exists: " + id);
        }
        Project project = new Project(id, title, description, null, deadline);
        projects.add(project);
        try {
            repository.save(projects);
        } catch (RuntimeException error) {
            projects.remove(project);
            throw error;
        }
        return project;
    }

    public Project updateProject(String id, String title, String description, Deadline deadline) {
        Project project = requireProject(id);
        String oldTitle = project.getTitle();
        String oldDescription = project.getDescription();
        Deadline oldDeadline = project.getDeadline();
        project.updateDetails(title, description, project.getTeam(), deadline);
        try {
            repository.save(projects);
        } catch (RuntimeException error) {
            project.updateDetails(oldTitle, oldDescription, project.getTeam(), oldDeadline);
            throw error;
        }
        return project;
    }

    public boolean deleteProject(String id) {
        Optional<Project> existing = findProject(id);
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

    public Team createTeam(String projectId, String name) {
        Project project = requireProject(projectId);
        if (project.getTeam() != null) throw new IllegalStateException("This project already has a team.");
        Team team = new Team(name);
        project.setTeam(team);
        try {
            repository.save(projects);
        } catch (RuntimeException error) {
            project.setTeam(null);
            throw error;
        }
        return team;
    }

    public void renameTeam(String projectId, String name) {
        Team team = requireTeam(projectId);
        String oldName = team.getName();
        team.setName(name);
        try {
            repository.save(projects);
        } catch (RuntimeException error) {
            team.setName(oldName);
            throw error;
        }
    }

    public Student addStudent(String projectId, String studentId, String name) {
        Team team = requireTeam(projectId);
        Student student = new Student(studentId, name);
        team.addMember(student);
        try {
            repository.save(projects);
        } catch (RuntimeException error) {
            team.removeMember(student.getId());
            throw error;
        }
        return student;
    }

    public boolean removeStudent(String projectId, String studentId) {
        Project project = requireProject(projectId);
        Team team = requireTeam(projectId);
        Student student = team.findMember(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));
        boolean hasAssignedTasks = project.getTasks().stream()
                .anyMatch(task -> task.getAssignee().map(assigned ->
                        assigned.getId().equals(student.getId())).orElse(false));
        if (hasAssignedTasks) {
            throw new IllegalStateException("Reassign or remove this student's tasks before removing them.");
        }
        team.removeMember(student.getId());
        try {
            repository.save(projects);
        } catch (RuntimeException error) {
            team.addMember(student);
            throw error;
        }
        return true;
    }

    public Task createTask(String projectId, String taskId, String title, String assigneeId,
                           Deadline deadline, TaskPriority priority) {
        Project project = requireProject(projectId);
        Student assignee = requireTeam(projectId).findMember(assigneeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Assignee is not a member of this project's team: " + assigneeId));
        Task task = new Task(taskId, project.getId(), title, assignee, deadline,
                priority, TaskStatus.NOT_STARTED);
        project.addTask(task);
        try {
            repository.save(projects);
        } catch (RuntimeException error) {
            project.removeTask(task.getId());
            throw error;
        }
        return task;
    }

    public Task updateTask(String projectId, String taskId, String title, String assigneeId,
                           Deadline deadline, TaskPriority priority, TaskStatus status) {
        Project project = requireProject(projectId);
        Task oldTask = requireTask(project, taskId);
        Student assignee = requireTeam(projectId).findMember(assigneeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Assignee is not a member of this project's team: " + assigneeId));
        Task replacement = oldTask.withDetails(title, assignee, deadline, priority, status);
        project.replaceTask(replacement);
        try {
            repository.save(projects);
        } catch (RuntimeException error) {
            project.replaceTask(oldTask);
            throw error;
        }
        return replacement;
    }

    public Task updateTaskStatus(String projectId, String taskId, TaskStatus status) {
        Project project = requireProject(projectId);
        Task task = requireTask(project, taskId);
        Student assignee = task.getAssignee()
                .orElseThrow(() -> new IllegalStateException("Assign this legacy task before changing its status."));
        return updateTask(projectId, taskId, task.getTitle(), assignee.getId(),
                task.getDeadline(), task.getPriority(), status);
    }

    public boolean deleteTask(String projectId, String taskId) {
        Project project = requireProject(projectId);
        Task task = requireTask(project, taskId);
        project.removeTask(task.getId());
        try {
            repository.save(projects);
        } catch (RuntimeException error) {
            project.addTask(task);
            throw error;
        }
        return true;
    }

    public List<Task> listTasks(String projectId) {
        return requireProject(projectId).getTasks().stream()
                .sorted(taskOrder())
                .toList();
    }

    public Optional<Task> findTask(String projectId, String taskId) {
        if (taskId == null) return Optional.empty();
        return requireProject(projectId).getTasks().stream()
                .filter(task -> task.getId().equals(taskId.trim()))
                .findFirst();
    }

    public List<Task> upcomingTasks(LocalDate today) {
        Objects.requireNonNull(today, "Current date is required.");
        return allTasks().stream()
                .filter(task -> task.getStatus() != TaskStatus.COMPLETED)
                .filter(task -> task.getDeadline().isUpcoming(today))
                .sorted(taskOrder())
                .toList();
    }

    public List<Task> overdueTasks(LocalDate today) {
        Objects.requireNonNull(today, "Current date is required.");
        return allTasks().stream()
                .filter(task -> task.getStatus() != TaskStatus.COMPLETED)
                .filter(task -> task.getDeadline().isOverdue(today))
                .sorted(taskOrder())
                .toList();
    }

    public ProgressReport progressReport(String projectId) {
        return new ProgressReport(requireProject(projectId));
    }

    public List<IndividualContributionReport> contributionReports(String projectId) {
        Project project = requireProject(projectId);
        if (project.getTeam() == null) return List.of();

        int totalCompletedWeight = project.getTasks().stream()
                .filter(task -> task.getStatus() == TaskStatus.COMPLETED)
                .mapToInt(Task::getPriorityWeight)
                .sum();
        return project.getTeam().getMembers().stream()
                .map(student -> contributionReport(project, student, totalCompletedWeight))
                .sorted(Comparator.comparing(
                        report -> report.getStudent().getName(), String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private IndividualContributionReport contributionReport(
            Project project, Student student, int totalCompletedWeight) {
        List<Task> assignedTasks = project.getTasks().stream()
                .filter(task -> task.getAssignee().map(assignee ->
                        assignee.getId().equals(student.getId())).orElse(false))
                .toList();
        int completedCount = 0;
        int completedWeight = 0;
        for (Task task : assignedTasks) {
            if (task.getStatus() == TaskStatus.COMPLETED) {
                completedCount++;
                completedWeight += task.getPriorityWeight();
            }
        }
        return new IndividualContributionReport(student, assignedTasks.size(), completedCount,
                completedWeight, totalCompletedWeight);
    }

    private List<Task> allTasks() {
        return projects.stream().flatMap(project -> project.getTasks().stream()).toList();
    }

    private static Comparator<Task> taskOrder() {
        return Comparator.comparing((Task task) -> task.getDeadline().getDate())
                .thenComparing(Task::getTitle, String.CASE_INSENSITIVE_ORDER);
    }

    private Project requireProject(String id) {
        return findProject(id).orElseThrow(() -> new IllegalArgumentException("Project not found: " + id));
    }

    private Team requireTeam(String projectId) {
        return Optional.ofNullable(requireProject(projectId).getTeam())
                .orElseThrow(() -> new IllegalStateException("Create a team for this project first."));
    }

    private Task requireTask(Project project, String taskId) {
        return findTask(project.getId(), taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
    }
}
