package com.studentpm.app;

import com.studentpm.model.Deadline;
import com.studentpm.model.IndividualContributionReport;
import com.studentpm.model.ProgressReport;
import com.studentpm.model.Project;
import com.studentpm.model.Student;
import com.studentpm.model.Task;
import com.studentpm.model.TaskPriority;
import com.studentpm.model.TaskStatus;
import com.studentpm.model.Team;
import com.studentpm.services.ProjectManager;
import com.studentpm.services.ProjectPersistenceException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;

/** Text-based menu for managing student projects. */
public final class ConsoleApplication {
    private final ProjectManager manager;
    private final BufferedReader input;
    private final PrintStream output;

    public ConsoleApplication(ProjectManager manager, InputStream input, PrintStream output) {
        this.manager = manager;
        this.input = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        this.output = output;
    }

    public void run() throws IOException {
        output.println("Student Project Management System");
        while (true) {
            output.println();
            output.println("1. List projects");
            output.println("2. Create project");
            output.println("3. Manage a project");
            output.println("4. Upcoming tasks");
            output.println("5. Overdue tasks");
            output.println("6. Project progress report");
            output.println("7. Individual contribution report");
            output.println("0. Save and exit");
            String choice = readLine("Select: ");
            if (choice == null || choice.trim().equals("0")) {
                output.println("Goodbye.");
                return;
            }
            switch (choice.trim()) {
                case "1" -> listProjects();
                case "2" -> createProject();
                case "3" -> manageProject();
                case "4" -> listDeadlineTasks(true);
                case "5" -> listDeadlineTasks(false);
                case "6" -> printProgressReport(selectProject());
                case "7" -> printContributionReport(selectProject());
                default -> output.println("Choose one of the listed options.");
            }
        }
    }

    private void listProjects() {
        List<Project> projects = manager.listProjects();
        if (projects.isEmpty()) {
            output.println("No projects yet.");
            return;
        }
        for (Project project : projects) {
            output.printf("%s | %s | deadline: %s | team: %s | tasks: %d%n",
                    project.getId(), project.getTitle(), display(project.getDeadline()),
                    project.getTeam() == null ? "none" : project.getTeam().getName(),
                    project.getTasks().size());
        }
    }

    private void createProject() throws IOException {
        String id = readRequired("Project ID: ");
        if (id == null) return;
        String title = readRequired("Project title: ");
        if (title == null) return;
        String description = readLine("Description (optional): ");
        if (description == null) return;
        DatePrompt deadline = readDeadline("Project deadline YYYY-MM-DD (blank for none): ", true);
        if (deadline.ended()) return;
        runSafely(() -> manager.createProject(id, title, description, deadline.deadline()),
                "Project created and saved.");
    }

    private void manageProject() throws IOException {
        Project project = selectProject();
        if (project == null) return;
        while (true) {
            output.println();
            output.println("Project " + project.getId() + " - " + project.getTitle());
            output.println("1. View project and tasks");
            output.println("2. Manage team");
            output.println("3. Add task");
            output.println("4. Edit task");
            output.println("5. Change task status");
            output.println("6. Remove task");
            output.println("7. Edit project details");
            output.println("8. Delete project");
            output.println("0. Back");
            String choice = readLine("Select: ");
            if (choice == null || choice.trim().equals("0")) return;
            switch (choice.trim()) {
                case "1" -> displayProject(project);
                case "2" -> manageTeam(project);
                case "3" -> addTask(project);
                case "4" -> editTask(project);
                case "5" -> changeTaskStatus(project);
                case "6" -> removeTask(project);
                case "7" -> editProject(project);
                case "8" -> {
                    if (confirm("Delete this project and all its data? Type yes: ")) {
                        runSafely(() -> manager.deleteProject(project.getId()),
                                "Project deleted and saved.");
                        return;
                    }
                }
                default -> output.println("Choose one of the listed options.");
            }
        }
    }

    private void manageTeam(Project project) throws IOException {
        while (true) {
            Team team = project.getTeam();
            output.println();
            output.println("Team: " + (team == null ? "none" : team.getName()));
            output.println("1. Create or rename team");
            output.println("2. Add student");
            output.println("3. Remove student");
            output.println("4. List team members");
            output.println("0. Back");
            String choice = readLine("Select: ");
            if (choice == null || choice.trim().equals("0")) return;
            switch (choice.trim()) {
                case "1" -> {
                    String name = readRequired("Team name: ");
                    if (name == null) return;
                    runSafely(() -> {
                        if (team == null) manager.createTeam(project.getId(), name);
                        else manager.renameTeam(project.getId(), name);
                    }, team == null ? "Team created and saved." : "Team renamed and saved.");
                }
                case "2" -> {
                    String id = readRequired("Student ID: ");
                    if (id == null) return;
                    String name = readRequired("Student name: ");
                    if (name == null) return;
                    runSafely(() -> manager.addStudent(project.getId(), id, name),
                            "Student added and saved.");
                }
                case "3" -> {
                    listTeamMembers(project);
                    String id = readRequired("Student ID to remove: ");
                    if (id == null) return;
                    runSafely(() -> manager.removeStudent(project.getId(), id),
                            "Student removed and saved.");
                }
                case "4" -> listTeamMembers(project);
                default -> output.println("Choose one of the listed options.");
            }
        }
    }

    private void listTeamMembers(Project project) {
        if (project.getTeam() == null || project.getTeam().getMembers().isEmpty()) {
            output.println("No team members.");
            return;
        }
        for (Student student : project.getTeam().getMembers()) {
            output.printf("%s | %s%n", student.getId(), student.getName());
        }
    }

    private void displayProject(Project project) {
        output.println(project.getId() + " | " + project.getTitle());
        output.println("Description: " + project.getDescription());
        output.println("Project deadline: " + display(project.getDeadline()));
        output.println("Team: " + (project.getTeam() == null ? "none" : project.getTeam()));
        if (project.getTeam() != null) listTeamMembers(project);
        listProjectTasks(project);
    }

    private void listProjectTasks(Project project) {
        if (project.getTasks().isEmpty()) {
            output.println("No tasks.");
            return;
        }
        for (Task task : manager.listTasks(project.getId())) printTask(task);
    }

    private void addTask(Project project) throws IOException {
        if (project.getTeam() == null || project.getTeam().getMembers().isEmpty()) {
            output.println("Create a team and add a student before assigning tasks.");
            return;
        }
        String id = readRequired("Task ID: ");
        if (id == null) return;
        String title = readRequired("Task title: ");
        if (title == null) return;
        listTeamMembers(project);
        String assigneeId = readRequired("Assignee student ID: ");
        if (assigneeId == null) return;
        DatePrompt deadline = readDeadline("Task deadline YYYY-MM-DD: ", false);
        if (deadline.ended()) return;
        TaskPriority priority = readPriority();
        if (priority == null) return;
        runSafely(() -> manager.createTask(project.getId(), id, title, assigneeId,
                deadline.deadline(), priority), "Task created and saved.");
    }

    private void editTask(Project project) throws IOException {
        Task task = selectTask(project);
        if (task == null) return;
        if (project.getTeam() == null || project.getTeam().getMembers().isEmpty()) {
            output.println("Add a team member before editing task assignment.");
            return;
        }
        String title = readRequired("New task title: ");
        if (title == null) return;
        listTeamMembers(project);
        String assigneeId = readRequired("New assignee student ID: ");
        if (assigneeId == null) return;
        DatePrompt deadline = readDeadline("New deadline YYYY-MM-DD: ", false);
        if (deadline.ended()) return;
        TaskPriority priority = readPriority();
        if (priority == null) return;
        TaskStatus status = readStatus();
        if (status == null) return;
        runSafely(() -> manager.updateTask(project.getId(), task.getId(), title, assigneeId,
                deadline.deadline(), priority, status), "Task updated and saved.");
    }

    private void changeTaskStatus(Project project) throws IOException {
        Task task = selectTask(project);
        if (task == null) return;
        TaskStatus status = readStatus();
        if (status == null) return;
        runSafely(() -> manager.updateTaskStatus(project.getId(), task.getId(), status),
                "Task status updated and saved.");
    }

    private void removeTask(Project project) throws IOException {
        Task task = selectTask(project);
        if (task == null) return;
        if (confirm("Remove task " + task.getId() + "? Type yes: ")) {
            runSafely(() -> manager.deleteTask(project.getId(), task.getId()),
                    "Task removed and saved.");
        }
    }

    private Task selectTask(Project project) throws IOException {
        listProjectTasks(project);
        String id = readRequired("Task ID: ");
        if (id == null) return null;
        Optional<Task> task = manager.findTask(project.getId(), id);
        if (task.isEmpty()) output.println("Task not found.");
        return task.orElse(null);
    }

    private void editProject(Project project) throws IOException {
        String title = readRequired("New project title: ");
        if (title == null) return;
        String description = readLine("New description: ");
        if (description == null) return;
        DatePrompt deadline = readDeadline("Project deadline YYYY-MM-DD (blank for none): ", true);
        if (deadline.ended()) return;
        runSafely(() -> manager.updateProject(project.getId(), title, description, deadline.deadline()),
                "Project details updated and saved.");
    }

    private void listDeadlineTasks(boolean upcoming) {
        List<Task> tasks = upcoming
                ? manager.upcomingTasks(LocalDate.now())
                : manager.overdueTasks(LocalDate.now());
        output.println(upcoming ? "Upcoming tasks (due today through 7 days ahead):"
                : "Overdue tasks (deadline before today):");
        if (tasks.isEmpty()) {
            output.println("None.");
            return;
        }
        for (Task task : tasks) printTask(task);
    }

    private void printTask(Task task) {
        String projectTitle = manager.findProject(task.getProjectId())
                .map(Project::getTitle).orElse("Unknown project");
        String assignee = task.getAssignee()
                .map(student -> student.getName() + " [" + student.getId() + "]")
                .orElse("Unassigned legacy task");
        output.printf("%s | %s | project: %s | assignee: %s | due: %s | priority: %s | status: %s%n",
                task.getId(), task.getTitle(), projectTitle, assignee, task.getDeadline(),
                task.getPriority().getLabel(), task.getStatus().getLabel());
    }

    private void printProgressReport(Project project) {
        if (project == null) return;
        ProgressReport report = manager.progressReport(project.getId());
        output.println("Project progress: " + project.getTitle());
        output.println("Total tasks: " + report.getTotalTasks());
        for (TaskStatus status : TaskStatus.values()) {
            output.println(status.getLabel() + ": " + report.getCount(status));
        }
        output.println("Completion: " + percentageOrUnavailable(report.getCompletionPercentage()));
    }

    private void printContributionReport(Project project) {
        if (project == null) return;
        output.println("Individual contributions: " + project.getTitle());
        output.println("Share = completed priority weight for student / total completed project priority weight.");
        output.println("Weights: Low=1, Medium=2, High=3.");
        List<IndividualContributionReport> reports = manager.contributionReports(project.getId());
        if (reports.isEmpty()) {
            output.println("No team members.");
            return;
        }
        for (IndividualContributionReport report : reports) {
            output.printf("%s [%s] | assigned: %d | completed: %d | weighted contribution: %s%n",
                    report.getStudent().getName(), report.getStudent().getId(),
                    report.getAssignedTaskCount(), report.getCompletedTaskCount(),
                    percentageOrUnavailable(report.getContributionPercentage()));
        }
    }

    private Project selectProject() throws IOException {
        listProjects();
        String id = readRequired("Project ID: ");
        if (id == null) return null;
        Optional<Project> project = manager.findProject(id);
        if (project.isEmpty()) output.println("Project not found.");
        return project.orElse(null);
    }

    private TaskPriority readPriority() throws IOException {
        while (true) {
            output.println("Priority: 1. Low  2. Medium  3. High");
            String choice = readLine("Select priority: ");
            if (choice == null) return null;
            switch (choice.trim()) {
                case "1" -> { return TaskPriority.LOW; }
                case "2" -> { return TaskPriority.MEDIUM; }
                case "3" -> { return TaskPriority.HIGH; }
                default -> output.println("Choose 1, 2, or 3.");
            }
        }
    }

    private TaskStatus readStatus() throws IOException {
        while (true) {
            output.println("Status: 1. Not Started  2. In Progress  3. Completed");
            String choice = readLine("Select status: ");
            if (choice == null) return null;
            switch (choice.trim()) {
                case "1" -> { return TaskStatus.NOT_STARTED; }
                case "2" -> { return TaskStatus.IN_PROGRESS; }
                case "3" -> { return TaskStatus.COMPLETED; }
                default -> output.println("Choose 1, 2, or 3.");
            }
        }
    }

    private DatePrompt readDeadline(String prompt, boolean optional) throws IOException {
        while (true) {
            String value = readLine(prompt);
            if (value == null) return new DatePrompt(true, null);
            if (optional && value.isBlank()) return new DatePrompt(false, null);
            try {
                return new DatePrompt(false, new Deadline(LocalDate.parse(value.trim())));
            } catch (DateTimeParseException error) {
                output.println("Enter a valid date in YYYY-MM-DD format.");
            }
        }
    }

    private String readRequired(String prompt) throws IOException {
        while (true) {
            String value = readLine(prompt);
            if (value == null) return null;
            if (!value.isBlank()) return value.trim();
            output.println("This value is required.");
        }
    }

    private boolean confirm(String prompt) throws IOException {
        String answer = readLine(prompt);
        return answer != null && answer.trim().equalsIgnoreCase("yes");
    }

    private String readLine(String prompt) throws IOException {
        output.print(prompt);
        output.flush();
        return input.readLine();
    }

    private void runSafely(Runnable operation, String successMessage) {
        try {
            operation.run();
            output.println(successMessage);
        } catch (IllegalArgumentException | IllegalStateException | ProjectPersistenceException error) {
            output.println("Error: " + error.getMessage());
        }
    }

    private static String display(Deadline deadline) {
        return deadline == null ? "not set" : deadline.toString();
    }

    private static String percentageOrUnavailable(OptionalDouble percentage) {
        return percentage.isEmpty()
                ? "Not available yet"
                : String.format(Locale.ROOT, "%.1f%%", percentage.getAsDouble());
    }

    private record DatePrompt(boolean ended, Deadline deadline) {}
}
