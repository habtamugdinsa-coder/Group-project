package com.studentpm.services;

import com.studentpm.model.Project;
import com.studentpm.model.Team;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class ProjectRepository {
    private final Path file;

    public ProjectRepository() {
        this(Path.of(System.getProperty("user.home"), ".student-project-manager", "projects.tsv"));
    }

    public ProjectRepository(Path file) {
        this.file = file;
    }

    public List<Project> load() {
        if (!Files.exists(file)) return new ArrayList<>();

        try {
            List<Project> projects = new ArrayList<>();
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] fields = line.split("\t", -1);
                if (fields.length < 6) throw new IllegalArgumentException("Invalid project data row.");

                String id = decode(fields[0]);
                String title = decode(fields[1]);
                String description = decode(fields[2]);
                String teamName = decode(fields[3]);
                String deadline = decode(fields[4]);
                int memberCount;
                try {
                    memberCount = Integer.parseInt(fields[5]);
                } catch (NumberFormatException error) {
                    throw new IllegalArgumentException("Invalid team member count.");
                }
                if (fields.length != 6 + memberCount) {
                    throw new IllegalArgumentException("Invalid team member data.");
                }

                Team team = null;
                if (!teamName.isBlank()) {
                    team = new Team(teamName);
                    for (int index = 0; index < memberCount; index++) {
                        team.addMember(decode(fields[6 + index]));
                    }
                }
                LocalDate parsedDeadline = deadline.isBlank() ? null : LocalDate.parse(deadline);
                projects.add(new Project(id, title, description, team, parsedDeadline));
            }
            return projects;
        } catch (IOException | IllegalArgumentException error) {
            throw new ProjectPersistenceException(
                    "Could not load saved projects. The data file may be damaged: " + file, error);
        }
    }

    public void save(List<Project> projects) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            List<String> lines = new ArrayList<>();
            for (Project project : projects) {
                Team team = project.getTeam();
                List<String> fields = new ArrayList<>();
                fields.add(encode(project.getId()));
                fields.add(encode(project.getTitle()));
                fields.add(encode(project.getDescription()));
                fields.add(encode(team == null ? "" : team.getName()));
                fields.add(encode(project.getDeadline() == null ? "" : project.getDeadline().toString()));
                fields.add(String.valueOf(team == null ? 0 : team.getMembers().size()));
                if (team != null) {
                    for (String member : team.getMembers()) fields.add(encode(member));
                }
                lines.add(String.join("\t", fields));
            }
            Files.write(temporary, lines, StandardCharsets.UTF_8);
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException | UnsupportedOperationException error) {
            throw new ProjectPersistenceException(
                    "Could not save projects to " + file + ". Check folder permissions and available disk space.",
                    error);
        }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }
}
