package com.studentpm;

import com.studentpm.model.Deadline;
import com.studentpm.model.Project;
import com.studentpm.model.Student;
import com.studentpm.model.Task;
import com.studentpm.model.TaskPriority;
import com.studentpm.model.TaskStatus;
import com.studentpm.model.Team;
import com.studentpm.service.ProgressReport;
import com.studentpm.service.ProjectCatalog;
import com.studentpm.service.TaskManager;
import com.studentpm.storage.FileStorage;
import com.studentpm.ui.Console;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Scanner input = new Scanner(System.in);
    private static final Console console = new Console(input);
    private static final ProjectCatalog projectCatalog = new ProjectCatalog();
    private static final TaskManager taskManager = new TaskManager();
    private static final ProgressReport progressReport = new ProgressReport();
    private static final FileStorage fileStorage = new FileStorage();
    private static final List<Student> students = new ArrayList<>();
    private static final List<Team> teams = new ArrayList<>();

    public static void main(String[] args) {
        loadAllData();

        int choice;
        do {
            displayMainMenu();
            choice = console.readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> projectMenu();
                case 2 -> teamMenu();
                case 3 -> taskMenu();
                case 4 -> deadlineMenu();
                case 5 -> progressTrackingMenu();
                case 6 -> progressReportingMenu();
                case 0 -> {
                    if (saveAllData()) {
                        System.out.println("Data saved. Thank you for using SPMS!");
                    } else {
                        System.out.println("Warning: One or more files could not be saved. Exiting SPMS.");
                    }
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 0);
    }

    private static void displayMainMenu() {
        System.out.println("\n====================================");
        System.out.println("  STUDENT PROJECT MANAGEMENT SYSTEM");
        System.out.println("====================================");
        System.out.println("1. Project Management");
        System.out.println("2. Team Management");
        System.out.println("3. Task Management");
        System.out.println("4. Deadline Management");
        System.out.println("5. Progress Tracking");
        System.out.println("6. Progress Reporting");
        System.out.println("0. Save & Exit");
        System.out.println("------------------------------------");
    }

    // ==================== 1. PROJECT MANAGEMENT ====================

    private static void projectMenu() {
        int choice;
        do {
            System.out.println("\n========== PROJECT MANAGEMENT ==========");
            System.out.println("1. Create Project");
            System.out.println("2. Display All Projects");
            System.out.println("3. Search Project");
            System.out.println("4. Update Project");
            System.out.println("5. Delete Project");
            System.out.println("0. Back to Main Menu");

            choice = console.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> createProject();
                case 2 -> displayProjects();
                case 3 -> searchProject();
                case 4 -> updateProject();
                case 5 -> deleteProject();
                case 0 -> System.out.println("Returning to main menu...");
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    private static void createProject() {
        try {
            System.out.println("\n--- Create New Project ---");
            String id = console.readNonEmpty("Enter Project ID: ");
            if (projectCatalog.findById(id).isPresent()) {
                System.out.println("Error: Project ID already exists: " + id);
                return;
            }
            String title = console.readNonEmpty("Enter Project Title: ");
            String description = console.readLine("Enter Project Description: ");

            LocalDate deadline = console.readDate("Enter Project Deadline (YYYY-MM-DD): ");
            if (deadline.isBefore(LocalDate.now())) {
                System.out.println("Project deadline cannot be in the past.");
                return;
            }

            TeamSelection selection = selectOrCreateTeam();
            Project project;
            try {
                project = projectCatalog.create(id, title, description, selection.team(), deadline);
            } catch (IllegalArgumentException e) {
                if (selection.created()) {
                    teams.remove(selection.team());
                }
                throw e;
            }
            saveAllData();
            System.out.println("Project created successfully: " + project);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void displayProjects() {
        System.out.println("\n--- All Projects ---");
        List<Project> projects = projectCatalog.listAll();
        if (projects.isEmpty()) {
            System.out.println("No projects available.");
            return;
        }
        for (Project project : projects) {
            System.out.println("----------------------------");
            System.out.println("Project ID: " + project.getId());
            System.out.println("Title: " + project.getTitle());
            System.out.println("Description: " + project.getDescription());
            System.out.println("Team: " + (project.getTeam() == null ? "Not Assigned" : project.getTeam()));
            System.out.println("Deadline: " + (project.getDeadline() == null ? "Not Set" : project.getDeadline()));
        }
    }

    private static void searchProject() {
        String query = console.readLine("Enter project ID or search keyword: ");
        List<Project> results = projectCatalog.search(query);
        if (results.isEmpty()) {
            System.out.println("No matching projects found.");
            return;
        }
        System.out.println("\n--- Search Results ---");
        for (Project project : results) {
            System.out.println("----------------------------");
            System.out.println(project);
        }
    }

    private static void updateProject() {
        try {
            String id = console.readNonEmpty("Enter Project ID to update: ");
            Optional<Project> existing = projectCatalog.findById(id);
            if (existing.isEmpty()) {
                System.out.println("Project not found.");
                return;
            }

            Project project = existing.get();
            String title = console.readNonEmpty("Enter New Title: ");
            String description = console.readLine("Enter New Description: ");
            LocalDate deadline = console.readDate("Enter New Deadline (YYYY-MM-DD): ");
            if (deadline.isBefore(LocalDate.now())) {
                System.out.println("Project deadline cannot be in the past.");
                return;
            }

            projectCatalog.update(id, title, description, project.getTeam(), deadline);
            saveAllData();
            System.out.println("Project updated successfully!");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void deleteProject() {
        String id = console.readNonEmpty("Enter Project ID to delete: ");
        List<Task> linkedTasks = taskManager.getTasksByProject(id);
        if (!projectCatalog.delete(id)) {
            System.out.println("Project not found.");
            return;
        }
        if (!linkedTasks.isEmpty()) {
            String answer = console.readLine(
                    "Project has " + linkedTasks.size() + " linked task(s). Also delete them? (y/n): ");
            if (answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes")) {
                int removed = taskManager.removeTasksByProject(id);
                System.out.println("Deleted " + removed + " linked task(s).");
            } else {
                System.out.println("Kept " + linkedTasks.size() + " task(s) (their project ID no longer exists).");
            }
        }
        saveAllData();
        System.out.println("Project deleted successfully!");
    }

    // ==================== 2. TEAM & STUDENT MANAGEMENT ====================

    private static void teamMenu() {
        int choice;
        do {
            System.out.println("\n========== TEAM MANAGEMENT ==========");
            System.out.println("1. Register Student");
            System.out.println("2. Display All Students");
            System.out.println("3. Create Team");
            System.out.println("4. Display All Teams");
            System.out.println("5. Add Student to Team");
            System.out.println("6. Remove Student from Team");
            System.out.println("7. Assign Team to Project");
            System.out.println("0. Back to Main Menu");

            choice = console.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> registerStudent();
                case 2 -> displayStudents();
                case 3 -> createTeam();
                case 4 -> displayTeams();
                case 5 -> addStudentToTeam();
                case 6 -> removeStudentFromTeam();
                case 7 -> assignTeamToProject();
                case 0 -> System.out.println("Returning to main menu...");
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    private static void registerStudent() {
        try {
            String id = console.readNonEmpty("Enter Student ID: ");
            if (findStudentById(id).isPresent()) {
                System.out.println("Student ID already exists.");
                return;
            }
            String name = console.readNonEmpty("Enter Student Name: ");
            Student student = new Student(id, name);
            students.add(student);
            saveAllData();
            System.out.println("Student registered: " + student);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void displayStudents() {
        System.out.println("\n--- All Students ---");
        if (students.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }
        for (Student student : students) {
            System.out.println(student);
        }
    }

    private static void createTeam() {
        try {
            String id = console.readNonEmpty("Enter Team ID: ");
            if (findTeamById(id).isPresent()) {
                System.out.println("Team ID already exists.");
                return;
            }
            String name = console.readNonEmpty("Enter Team Name: ");
            Team team = new Team(id, name);
            teams.add(team);
            saveAllData();
            System.out.println("Team created: " + team);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void displayTeams() {
        System.out.println("\n--- All Teams ---");
        if (teams.isEmpty()) {
            System.out.println("No teams available.");
            return;
        }
        for (Team team : teams) {
            System.out.println("----------------------------");
            System.out.println(team);
            for (Student member : team.getMembers()) {
                System.out.println("  - " + member);
            }
        }
    }

    private static void addStudentToTeam() {
        String teamId = console.readNonEmpty("Enter Team ID: ");
        Optional<Team> teamOpt = findTeamById(teamId);
        if (teamOpt.isEmpty()) {
            System.out.println("Team not found.");
            return;
        }

        String studentId = console.readNonEmpty("Enter Student ID: ");
        Optional<Student> studentOpt = findStudentById(studentId);
        if (studentOpt.isEmpty()) {
            System.out.println("Student not found. Register the student first.");
            return;
        }

        if (teamOpt.get().addMember(studentOpt.get())) {
            saveAllData();
            System.out.println("Student added to team successfully.");
        } else {
            System.out.println("Student is already a member of this team.");
        }
    }

    private static void removeStudentFromTeam() {
        String teamId = console.readNonEmpty("Enter Team ID: ");
        Optional<Team> teamOpt = findTeamById(teamId);
        if (teamOpt.isEmpty()) {
            System.out.println("Team not found.");
            return;
        }

        String studentId = console.readNonEmpty("Enter Student ID to remove: ");
        if (teamOpt.get().removeMemberById(studentId)) {
            saveAllData();
            System.out.println("Student removed from team.");
        } else {
            System.out.println("Student not found in this team.");
        }
    }

    private static void assignTeamToProject() {
        String projectId = console.readNonEmpty("Enter Project ID: ");
        Optional<Project> projectOpt = projectCatalog.findById(projectId);
        if (projectOpt.isEmpty()) {
            System.out.println("Project not found.");
            return;
        }

        String teamId = console.readNonEmpty("Enter Team ID: ");
        Optional<Team> teamOpt = findTeamById(teamId);
        if (teamOpt.isEmpty()) {
            System.out.println("Team not found.");
            return;
        }

        projectOpt.get().setTeam(teamOpt.get());
        saveAllData();
        System.out.println("Team assigned to project successfully.");
    }

    // ==================== 3. TASK MANAGEMENT ====================

    private static void taskMenu() {
        int choice;
        do {
            System.out.println("\n========== TASK MANAGEMENT ==========");
            System.out.println("1. Create Task");
            System.out.println("2. Display All Tasks");
            System.out.println("3. Display Tasks by Project");
            System.out.println("4. Update Task Details");
            System.out.println("5. Assign Task to Student");
            System.out.println("6. Update Task Status");
            System.out.println("7. Update Task Priority");
            System.out.println("8. Delete Task");
            System.out.println("0. Back to Main Menu");

            choice = console.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> createTask();
                case 2 -> taskManager.displayAllTasks();
                case 3 -> displayTasksByProject();
                case 4 -> updateTask();
                case 5 -> assignTask();
                case 6 -> updateTaskStatus();
                case 7 -> updateTaskPriority();
                case 8 -> deleteTask();
                case 0 -> System.out.println("Returning to main menu...");
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    private static void createTask() {
        try {
            String taskId = console.readNonEmpty("Enter Task ID: ");
            String title = console.readNonEmpty("Enter Task Title: ");
            String description = console.readLine("Enter Task Description: ");
            String projectId = console.readNonEmpty("Enter Project ID: ");
            if (projectCatalog.findById(projectId).isEmpty()) {
                System.out.println("Warning: No project with ID '" + projectId + "' exists yet.");
            }
            LocalDate dueDate = console.readDate("Enter Task Due Date (YYYY-MM-DD): ");
            TaskPriority priority = console.readPriority("Enter Task Priority");

            Task task = new Task(taskId, title, description, projectId, new Deadline(dueDate), priority);
            taskManager.addTask(task);
            saveAllData();
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void displayTasksByProject() {
        String projectId = console.readNonEmpty("Enter Project ID: ");
        List<Task> tasks = taskManager.getTasksByProject(projectId);
        if (tasks.isEmpty()) {
            System.out.println("No tasks found for this project.");
            return;
        }
        for (Task task : tasks) {
            System.out.println("----------------------");
            System.out.println(task);
        }
    }

    private static void updateTask() {
        try {
            String taskId = console.readNonEmpty("Enter Task ID to update: ");
            if (taskManager.findTaskById(taskId) == null) {
                System.out.println("Task not found!");
                return;
            }
            String title = console.readNonEmpty("Enter New Title: ");
            String description = console.readLine("Enter New Description: ");
            LocalDate dueDate = console.readDate("Enter New Due Date (YYYY-MM-DD): ");
            TaskPriority priority = console.readPriority("Enter New Priority");

            if (taskManager.updateTask(taskId, title, description, new Deadline(dueDate), priority)) {
                saveAllData();
                System.out.println("Task updated successfully!");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void assignTask() {
        try {
            String taskId = console.readNonEmpty("Enter Task ID: ");
            String studentId = console.readNonEmpty("Enter Student ID: ");
            if (findStudentById(studentId).isEmpty()) {
                System.out.println("Warning: Student '" + studentId + "' is not registered yet.");
            }
            if (taskManager.assignTask(taskId, studentId)) {
                saveAllData();
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void updateTaskStatus() {
        String taskId = console.readNonEmpty("Enter Task ID: ");
        TaskStatus status = console.readStatus("Enter New Status");
        if (taskManager.updateTaskStatus(taskId, status)) {
            saveAllData();
        }
    }

    private static void updateTaskPriority() {
        String taskId = console.readNonEmpty("Enter Task ID: ");
        TaskPriority priority = console.readPriority("Enter New Priority");
        if (taskManager.updateTaskPriority(taskId, priority)) {
            saveAllData();
        }
    }

    private static void deleteTask() {
        String taskId = console.readNonEmpty("Enter Task ID to delete: ");
        if (taskManager.deleteTask(taskId)) {
            saveAllData();
            System.out.println("Task deleted successfully!");
        } else {
            System.out.println("Task not found!");
        }
    }

    // ==================== 4. DEADLINE MANAGEMENT ====================

    private static void deadlineMenu() {
        int choice;
        do {
            System.out.println("\n========== DEADLINE MANAGEMENT ==========");
            System.out.println("1. View Overdue Tasks");
            System.out.println("2. View Tasks Due Today");
            System.out.println("3. View All Task Deadlines (Sorted)");
            System.out.println("4. Update Task Deadline");
            System.out.println("0. Back to Main Menu");

            choice = console.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> taskManager.displayOverdueTasks();
                case 2 -> displayDueTodayTasks();
                case 3 -> displaySortedDeadlines();
                case 4 -> updateTaskDeadline();
                case 0 -> System.out.println("Returning to main menu...");
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    private static void displayDueTodayTasks() {
        List<Task> dueToday = taskManager.getDueTodayTasks();
        if (dueToday.isEmpty()) {
            System.out.println("No tasks due today!");
            return;
        }
        System.out.println("TASKS DUE TODAY:");
        for (Task task : dueToday) {
            System.out.println("----------------------");
            System.out.println(task);
        }
    }

    private static void displaySortedDeadlines() {
        List<Task> sorted = taskManager.getTasksSortedByDeadline();
        if (sorted.isEmpty()) {
            System.out.println("No tasks available.");
            return;
        }
        System.out.println("\n--- Task Deadlines ---");
        for (Task task : sorted) {
            System.out.printf("%s | %s (%s) | %s | Overdue: %s%n",
                    task.getDeadline(),
                    task.getTitle(),
                    task.getTaskId(),
                    task.getStatus(),
                    task.isOverdue() ? "Yes" : "No");
        }
    }

    private static void updateTaskDeadline() {
        String taskId = console.readNonEmpty("Enter Task ID: ");
        LocalDate dueDate = console.readDate("Enter New Due Date (YYYY-MM-DD): ");
        if (taskManager.updateTaskDeadline(taskId, new Deadline(dueDate))) {
            saveAllData();
            System.out.println("Task deadline updated!");
        }
    }

    // ==================== 5. PROGRESS TRACKING ====================

    private static void progressTrackingMenu() {
        int choice;
        do {
            System.out.println("\n========== PROGRESS TRACKING ==========");
            System.out.println("1. All Projects Progress Summary");
            System.out.println("2. All Students Progress Summary");
            System.out.println("0. Back to Main Menu");

            choice = console.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> showAllProjectsProgress();
                case 2 -> showAllStudentsProgress();
                case 0 -> System.out.println("Returning to main menu...");
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    private static void showAllProjectsProgress() {
        List<Project> projects = projectCatalog.listAll();
        if (projects.isEmpty()) {
            System.out.println("No projects available.");
            return;
        }
        List<Task> allTasks;
        for (Project project : projects) {
            allTasks = taskManager.getTasksByProject(project.getId());
            ProgressReport.Stats stats = progressReport.calculateProjectStats(allTasks);
            System.out.printf("%s (%s): %.1f%% complete | %d/%d done | %d in progress | %d not started | %d overdue%n",
                    project.getTitle(),
                    project.getId(),
                    stats.completionPercentage(),
                    stats.completed(),
                    stats.total(),
                    stats.inProgress(),
                    stats.notStarted(),
                    stats.overdue());
        }
    }

    private static void showAllStudentsProgress() {
        if (students.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }
        List<Task> allTasks = taskManager.getAllTasks();
        for (Student student : students) {
            ProgressReport.Stats stats = progressReport.calculateStudentStats(student, allTasks);
            System.out.printf("%s (%s): %.1f%% complete | %d/%d done | %d overdue%n",
                    student.getName(),
                    student.getId(),
                    stats.completionPercentage(),
                    stats.completed(),
                    stats.total(),
                    stats.overdue());
        }
    }

    // ==================== 6. PROGRESS REPORTING ====================

    private static void progressReportingMenu() {
        int choice;
        do {
            System.out.println("\n========== PROGRESS REPORTING ==========");
            System.out.println("1. Project Progress Report");
            System.out.println("2. Individual Student Contribution Report");
            System.out.println("0. Back to Main Menu");

            choice = console.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> {
                    String projectId = console.readNonEmpty("Enter Project ID: ");
                    Optional<Project> projectOpt = projectCatalog.findById(projectId);
                    if (projectOpt.isEmpty()) {
                        System.out.println("Project not found.");
                    } else {
                        Project project = projectOpt.get();
                        progressReport.generateProjectReport(
                                project, taskManager.getTasksByProject(project.getId()));
                    }
                }
                case 2 -> {
                    String studentId = console.readNonEmpty("Enter Student ID: ");
                    Optional<Student> studentOpt = findStudentById(studentId);
                    if (studentOpt.isEmpty()) {
                        System.out.println("Student not found.");
                    } else {
                        progressReport.generateStudentReport(studentOpt.get(), taskManager.getAllTasks());
                    }
                }
                case 0 -> System.out.println("Returning to main menu...");
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    // ==================== HELPERS & STORAGE ====================

    private record TeamSelection(Team team, boolean created) {
    }

    private static TeamSelection selectOrCreateTeam() {
        String teamId = console.readNonEmpty("Enter Team ID: ");
        Optional<Team> existing = findTeamById(teamId);
        if (existing.isPresent()) {
            return new TeamSelection(existing.get(), false);
        }
        String teamName = console.readNonEmpty("New team — enter Team Name: ");
        Team team = new Team(teamId, teamName);
        teams.add(team);
        return new TeamSelection(team, true);
    }

    private static Optional<Student> findStudentById(String id) {
        String target = id.trim();
        return students.stream().filter(s -> s.getId().equalsIgnoreCase(target)).findFirst();
    }

    private static Optional<Team> findTeamById(String id) {
        String target = id.trim();
        return teams.stream().filter(t -> t.getId().equalsIgnoreCase(target)).findFirst();
    }

    private static void loadAllData() {
        students.clear();
        students.addAll(fileStorage.loadStudents());

        teams.clear();
        teams.addAll(fileStorage.loadTeams(students));

        for (Project project : fileStorage.loadProjects(teams)) {
            if (projectCatalog.findById(project.getId()).isEmpty()) {
                projectCatalog.create(
                        project.getId(),
                        project.getTitle(),
                        project.getDescription(),
                        project.getTeam(),
                        project.getDeadline());
            }
        }

        for (Task task : fileStorage.loadTasks()) {
            if (taskManager.findTaskById(task.getTaskId()) == null) {
                taskManager.loadTask(task);
            }
        }
    }

    private static boolean saveAllData() {
        boolean ok = true;
        ok &= fileStorage.saveStudents(students);
        ok &= fileStorage.saveTeams(teams);
        ok &= fileStorage.saveProjects(projectCatalog.listAll());
        ok &= fileStorage.saveTasks(taskManager.getAllTasks());
        return ok;
    }
}
