package com.studentpm.services;

import com.studentpm.model.Deadline;
import com.studentpm.model.Project;
import com.studentpm.model.Student;
import com.studentpm.model.Task;
import com.studentpm.model.TaskPriority;
import com.studentpm.model.TaskStatus;
import com.studentpm.model.Team;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** UTF-8 TSV persistence with Base64-encoded values and legacy row support. */
public final class TextFileProjectRepository implements ProjectRepository {
    private static final String FORMAT_VERSION = "V2";
    private final Path file;

    public TextFileProjectRepository() {
        this(Path.of(System.getProperty("user.home"), ".student-project-manager", "projects.tsv"));
    }

    public TextFileProjectRepository(Path file) {
        this.file = Objects.requireNonNull(file, "Data file path is required.");
    }

    @Override
    public List<Project> load() {
        if (!Files.exists(file)) return new ArrayList<>();

        try {
            List<Project> projects = new ArrayList<>();
            Set<String> projectIds = new HashSet<>();
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] fields = line.split("\t", -1);
                Project project = fields[0].equals(FORMAT_VERSION)
                        ? loadCurrentRow(fields) : loadLegacyRow(fields);
                if (!projectIds.add(project.getId())) {
                    throw new IllegalArgumentException("Duplicate project ID in data file: " + project.getId());
                }
                projects.add(project);
            }
            return projects;
        } catch (IOException | DateTimeException | IllegalArgumentException error) {
            throw new ProjectPersistenceException(
                    "Could not load saved projects. The data file may be damaged: " + file, error);
        }
    }

    @Override
    public void save(List<Project> projects) {
        Objects.requireNonNull(projects, "Projects are required.");
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            List<String> lines = new ArrayList<>();
            for (Project project : projects) lines.add(serialize(project));
            Files.write(temporary, lines, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException error) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | UnsupportedOperationException error) {
            throw new ProjectPersistenceException(
                    "Could not save projects to " + file + ". Check folder permissions and available disk space.",
                    error);
        }
    }

    private static Project loadCurrentRow(String[] fields) {
        FieldReader reader = new FieldReader(fields, 1);
        String projectId = reader.decoded();
        String title = reader.decoded();
        String description = reader.decoded();
        Deadline projectDeadline = parseOptionalDeadline(reader.decoded());
        String teamName = reader.decoded();
        int memberCount = reader.count("team member");

        Team team = teamName.isEmpty() ? null : new Team(teamName);
        if (memberCount > 0 && team == null) {
            throw new IllegalArgumentException("Team members exist without a team name.");
        }
        List<Student> students = new ArrayList<>();
        for (int index = 0; index < memberCount; index++) {
            Student student = new Student(reader.decoded(), reader.decoded());
            if (team.findMember(student.getId()).isPresent()) {
                throw new IllegalArgumentException("Duplicate team member ID: " + student.getId());
            }
            team.addMember(student);
            students.add(student);
        }

        Project project = new Project(projectId, title, description, team, projectDeadline);
        int taskCount = reader.count("task");
        for (int index = 0; index < taskCount; index++) {
            String taskId = reader.decoded();
            String taskTitle = reader.decoded();
            String assigneeId = reader.decoded();
            Student assignee = findStudent(students, assigneeId);
            if (!assigneeId.isEmpty() && assignee == null) {
                throw new IllegalArgumentException("Task assignee is not a member of the project team.");
            }
            Deadline deadline = new Deadline(LocalDate.parse(reader.decoded()));
            TaskPriority priority = TaskPriority.valueOf(reader.decoded());
            TaskStatus status = TaskStatus.valueOf(reader.decoded());
            project.addTask(Task.restore(taskId, projectId, taskTitle, assignee, deadline, priority, status));
        }
        reader.requireEnd();
        return project;
    }

    private static Project loadLegacyRow(String[] fields) {
        if (fields.length < 6) throw new IllegalArgumentException("Invalid legacy project data row.");
        String projectId = decode(fields[0]);
        String title = decode(fields[1]);
        String description = decode(fields[2]);
        String teamName = decode(fields[3]);
        Deadline projectDeadline = parseOptionalDeadline(decode(fields[4]));
        int memberCount = parseCount(fields[5], "team member");
        if (memberCount > fields.length - 6) {
            throw new IllegalArgumentException("Invalid legacy team member data.");
        }
        int memberEnd = 6 + memberCount;

        Team team = teamName.isEmpty() ? null : new Team(teamName);
        if (memberCount > 0 && team == null) {
            throw new IllegalArgumentException("Legacy team members exist without a team name.");
        }
        for (int index = 0; index < memberCount; index++) {
            team.addMember(new Student("legacy-" + projectId + "-" + index, decode(fields[6 + index])));
        }

        Project project = new Project(projectId, title, description, team, projectDeadline);
        if (fields.length == memberEnd) return project;

        int taskCount = parseCount(fields[memberEnd], "task");
        int taskStart = memberEnd + 1;
        long expectedLength = (long) taskStart + 3L * taskCount;
        if (taskCount < 0 || fields.length != expectedLength) {
            throw new IllegalArgumentException("Invalid legacy task data.");
        }
        for (int index = 0; index < taskCount; index++) {
            int fieldIndex = taskStart + index * 3;
            project.addTask(Task.restore(
                    decode(fields[fieldIndex]),
                    projectId,
                    decode(fields[fieldIndex + 1]),
                    null,
                    new Deadline(LocalDate.parse(decode(fields[fieldIndex + 2]))),
                    TaskPriority.MEDIUM,
                    TaskStatus.NOT_STARTED));
        }
        return project;
    }

    private static String serialize(Project project) {
        List<String> fields = new ArrayList<>();
        fields.add(FORMAT_VERSION);
        fields.add(encode(project.getId()));
        fields.add(encode(project.getTitle()));
        fields.add(encode(project.getDescription()));
        fields.add(encode(project.getDeadline() == null ? "" : project.getDeadline().getDate().toString()));

        Team team = project.getTeam();
        fields.add(encode(team == null ? "" : team.getName()));
        fields.add(String.valueOf(team == null ? 0 : team.getMembers().size()));
        if (team != null) {
            for (Student student : team.getMembers()) {
                fields.add(encode(student.getId()));
                fields.add(encode(student.getName()));
            }
        }

        fields.add(String.valueOf(project.getTasks().size()));
        for (Task task : project.getTasks()) {
            fields.add(encode(task.getId()));
            fields.add(encode(task.getTitle()));
            fields.add(encode(task.getAssignee().map(Student::getId).orElse("")));
            fields.add(encode(task.getDeadline().getDate().toString()));
            fields.add(encode(task.getPriority().name()));
            fields.add(encode(task.getStatus().name()));
        }
        return String.join("\t", fields);
    }

    private static Student findStudent(List<Student> students, String id) {
        return students.stream().filter(student -> student.getId().equals(id)).findFirst().orElse(null);
    }

    private static Deadline parseOptionalDeadline(String value) {
        return value.isEmpty() ? null : new Deadline(LocalDate.parse(value));
    }

    private static int parseCount(String value, String label) {
        try {
            int count = Integer.parseInt(value);
            if (count < 0) throw new IllegalArgumentException("Invalid " + label + " count.");
            return count;
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Invalid " + label + " count.", error);
        }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private static final class FieldReader {
        private final String[] fields;
        private int index;

        private FieldReader(String[] fields, int index) {
            this.fields = fields;
            this.index = index;
        }

        private String decoded() {
            if (index >= fields.length) throw new IllegalArgumentException("Incomplete project record.");
            return decode(fields[index++]);
        }

        private int count(String label) {
            if (index >= fields.length) throw new IllegalArgumentException("Missing " + label + " count.");
            return parseCount(fields[index++], label);
        }

        private void requireEnd() {
            if (index != fields.length) throw new IllegalArgumentException("Unexpected fields in project record.");
        }
    }
}
