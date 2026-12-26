package com.studentpm.storage;

import com.studentpm.model.Deadline;
import com.studentpm.model.Project;
import com.studentpm.model.Student;
import com.studentpm.model.Task;
import com.studentpm.model.TaskPriority;
import com.studentpm.model.TaskStatus;
import com.studentpm.model.Team;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Handles saving and loading StudentPM entities to plain text files under data/. */
public class FileStorage {

    private static final String DELIMITER = "\t";
    private static final String STUDENTS_FILE = "students.txt";
    private static final String TEAMS_FILE = "teams.txt";
    private static final String PROJECTS_FILE = "projects.txt";
    private static final String TASKS_FILE = "tasks.txt";

    private final Path dataFolder;

    public FileStorage() {
        this(Paths.get("data"));
    }

    public FileStorage(Path dataFolder) {
        this.dataFolder = dataFolder;
    }

    public boolean saveRecords(String fileName, List<String> records) {
        try {
            Files.createDirectories(dataFolder);
            Path filePath = dataFolder.resolve(fileName);
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                for (String record : records) {
                    writer.write(record);
                    writer.newLine();
                }
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error saving " + fileName + ": " + e.getMessage());
            return false;
        }
    }

    public List<String> loadRecords(String fileName) {
        List<String> records = new ArrayList<>();
        Path filePath = dataFolder.resolve(fileName);
        if (!Files.exists(filePath)) {
            return records;
        }
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isEmpty()) {
                    records.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading " + fileName + ": " + e.getMessage());
        }
        return records;
    }

    // Students: id \t name
    public boolean saveStudents(List<Student> students) {
        List<String> records = new ArrayList<>();
        for (Student student : students) {
            records.add(escape(student.getId()) + DELIMITER + escape(student.getName()));
        }
        return saveRecords(STUDENTS_FILE, records);
    }

    public List<Student> loadStudents() {
        List<Student> students = new ArrayList<>();
        for (String line : loadRecords(STUDENTS_FILE)) {
            String[] parts = line.split(DELIMITER, -1);
            if (parts.length < 2) {
                continue;
            }
            try {
                students.add(new Student(unescape(parts[0]), unescape(parts[1])));
            } catch (IllegalArgumentException e) {
                System.out.println("Skipping invalid student record: " + e.getMessage());
            }
        }
        return students;
    }

    // Teams: id \t name \t memberId1,memberId2,...
    public boolean saveTeams(List<Team> teams) {
        List<String> records = new ArrayList<>();
        for (Team team : teams) {
            StringBuilder memberIds = new StringBuilder();
            List<Student> members = team.getMembers();
            for (int i = 0; i < members.size(); i++) {
                if (i > 0) {
                    memberIds.append(',');
                }
                memberIds.append(escape(members.get(i).getId()));
            }
            records.add(escape(team.getId()) + DELIMITER + escape(team.getName()) + DELIMITER + memberIds);
        }
        return saveRecords(TEAMS_FILE, records);
    }

    public List<Team> loadTeams(List<Student> students) {
        List<Team> teams = new ArrayList<>();
        for (String line : loadRecords(TEAMS_FILE)) {
            String[] parts = line.split(DELIMITER, -1);
            if (parts.length < 2) {
                continue;
            }
            try {
                Team team = new Team(unescape(parts[0]), unescape(parts[1]));
                if (parts.length >= 3 && !parts[2].isEmpty()) {
                    for (String rawId : parts[2].split(",")) {
                        String memberId = unescape(rawId);
                        students.stream()
                                .filter(s -> s.getId().equalsIgnoreCase(memberId))
                                .findFirst()
                                .ifPresent(team::addMember);
                    }
                }
                teams.add(team);
            } catch (IllegalArgumentException e) {
                System.out.println("Skipping invalid team record: " + e.getMessage());
            }
        }
        return teams;
    }

    // Projects: id \t title \t description \t teamId \t deadline
    public boolean saveProjects(List<Project> projects) {
        List<String> records = new ArrayList<>();
        for (Project project : projects) {
            String teamId = project.getTeam() == null ? "" : escape(project.getTeam().getId());
            String deadline = project.getDeadline() == null ? "" : project.getDeadline().toString();
            records.add(String.join(DELIMITER,
                    escape(project.getId()),
                    escape(project.getTitle()),
                    escape(project.getDescription()),
                    teamId,
                    deadline));
        }
        return saveRecords(PROJECTS_FILE, records);
    }

    public List<Project> loadProjects(List<Team> teams) {
        List<Project> projects = new ArrayList<>();
        for (String line : loadRecords(PROJECTS_FILE)) {
            String[] parts = line.split(DELIMITER, -1);
            if (parts.length < 5) {
                continue;
            }
            try {
                String id = unescape(parts[0]);
                String title = unescape(parts[1]);
                String description = unescape(parts[2]);
                String teamId = unescape(parts[3]);
                Team team = teamId.isEmpty()
                        ? null
                        : teams.stream()
                                .filter(t -> t.getId().equalsIgnoreCase(teamId))
                                .findFirst()
                                .orElse(null);
                LocalDate deadline = parts[4].isEmpty() ? null : LocalDate.parse(parts[4]);
                projects.add(new Project(id, title, description, team, deadline));
            } catch (RuntimeException e) {
                System.out.println("Skipping invalid project record: " + e.getMessage());
            }
        }
        return projects;
    }

    // Tasks: taskId \t title \t description \t projectId \t assignedStudentId \t dueDate \t status \t priority
    public boolean saveTasks(List<Task> tasks) {
        List<String> records = new ArrayList<>();
        for (Task task : tasks) {
            String assignedId = task.getAssignedStudentId() == null ? "" : escape(task.getAssignedStudentId());
            records.add(String.join(DELIMITER,
                    escape(task.getTaskId()),
                    escape(task.getTitle()),
                    escape(task.getDescription()),
                    escape(task.getProjectId()),
                    assignedId,
                    task.getDeadline().getDueDate().toString(),
                    task.getStatus().name(),
                    task.getPriority().name()));
        }
        return saveRecords(TASKS_FILE, records);
    }

    public List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        for (String line : loadRecords(TASKS_FILE)) {
            String[] parts = line.split(DELIMITER, -1);
            if (parts.length < 8) {
                continue;
            }
            try {
                String taskId = unescape(parts[0]);
                String title = unescape(parts[1]);
                String description = unescape(parts[2]);
                String projectId = unescape(parts[3]);
                String assignedId = unescape(parts[4]);
                LocalDate dueDate = LocalDate.parse(parts[5]);
                TaskStatus status = TaskStatus.valueOf(parts[6]);
                TaskPriority priority = TaskPriority.valueOf(parts[7]);

                Task task = new Task(taskId, title, description, projectId, new Deadline(dueDate), priority);
                task.setStatus(status);
                if (!assignedId.isEmpty()) {
                    task.assignToStudent(assignedId);
                }
                tasks.add(task);
            } catch (RuntimeException e) {
                System.out.println("Skipping invalid task record: " + e.getMessage());
            }
        }
        return tasks;
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\t", "\\t")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace(",", "\\c");
    }

    private static String unescape(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                switch (next) {
                    case '\\' -> out.append('\\');
                    case 't' -> out.append('\t');
                    case 'r' -> out.append('\r');
                    case 'n' -> out.append('\n');
                    case 'c' -> out.append(',');
                    default -> out.append(next);
                }
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }
}
