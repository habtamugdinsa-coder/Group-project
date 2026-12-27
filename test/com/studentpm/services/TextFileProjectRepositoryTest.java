package com.studentpm.services;

import com.studentpm.model.Project;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TextFileProjectRepositoryTest {

    @TempDir
    Path tempDirectory;

    @Test
    void returnsEmptyListWhenDataFileDoesNotExist() {
        TextFileProjectRepository repository =
                new TextFileProjectRepository(tempDirectory.resolve("missing.tsv"));

        assertTrue(repository.load().isEmpty());
    }

    @Test
    void savesAndLoadsMultipleProjects() {
        Path file = tempDirectory.resolve("multiple.tsv");
        TextFileProjectRepository repository = new TextFileProjectRepository(file);
        ProjectManager manager = new ProjectManager(repository);

        manager.createProject("P-1", "First Project", "First description", null);
        manager.createProject("P-2", "Second Project", "Second description", null);

        List<Project> projects = repository.load();

        assertEquals(2, projects.size());
        assertEquals("P-1", projects.get(0).getId());
        assertEquals("P-2", projects.get(1).getId());
    }

    @Test
    void preservesUnicodeAndSpecialCharacters() {
        Path file = tempDirectory.resolve("unicode.tsv");
        TextFileProjectRepository repository = new TextFileProjectRepository(file);
        ProjectManager manager = new ProjectManager(repository);

        manager.createProject(
                "P-3",
                "研究 Project",
                "Description with tabs\tand symbols | café",
                null
        );
        manager.createTeam("P-3", "Équipe");
        manager.addStudent("P-3", "S-3", "ቢኒያም");

        Project loaded = repository.load().get(0);

        assertEquals("研究 Project", loaded.getTitle());
        assertEquals("Description with tabs\tand symbols | café",
                loaded.getDescription());
        assertEquals("Équipe", loaded.getTeam().getName());
        assertEquals("ቢኒያም",
                loaded.getTeam().getMembers().get(0).getName());
    }

    @Test
    void rejectsDuplicateProjectIds() {
        Path file = tempDirectory.resolve("duplicates.tsv");
        TextFileProjectRepository repository = new TextFileProjectRepository(file);
        ProjectManager manager = new ProjectManager(repository);

        manager.createProject("P-4", "Duplicate test", "", null);

        Project project = repository.load().get(0);
        repository.save(List.of(project, project));

        assertThrows(ProjectPersistenceException.class, repository::load);
    }

    @Test
    void rejectsInvalidBase64Data() throws Exception {
        Path file = tempDirectory.resolve("invalid.tsv");
        TextFileProjectRepository repository = new TextFileProjectRepository(file);
        ProjectManager manager = new ProjectManager(repository);

        manager.createProject("P-5", "Valid project", "", null);

        String row = Files.readString(file, StandardCharsets.UTF_8);
        String[] fields = row.split("\t", -1);
        fields[1] = "%%%INVALID%%%";
        Files.writeString(file, String.join("\t", fields), StandardCharsets.UTF_8);

        assertThrows(ProjectPersistenceException.class, repository::load);
    }
}