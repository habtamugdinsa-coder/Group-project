package com.studentpm.services;

import com.studentpm.model.Team;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.time.LocalDate;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ProjectCatalogTest {
    @TempDir
    Path tempDirectory;

    @Test
    void createsUpdatesSearchesAndDeletesProject() {
        ProjectCatalog catalog = new ProjectCatalog(
                new ProjectRepository(tempDirectory.resolve("projects.tsv")));
        Team team = new Team("Alpha");
        team.addMember("Amina");

        catalog.create("CS-101", "Library System", "Design an academic library",
                team, LocalDate.of(2026, 5, 30));

        assertEquals(1, catalog.search("library").size());
        catalog.update("CS-101", "Campus Library", "Updated description",
                team, LocalDate.of(2026, 6, 1));
        assertEquals("Campus Library", catalog.findById("CS-101").orElseThrow().getTitle());
        assertTrue(catalog.delete("CS-101"));
        assertTrue(catalog.listAll().isEmpty());
    }

    @Test
    void rejectsDuplicateProjectId() {
        ProjectCatalog catalog = new ProjectCatalog(
                new ProjectRepository(tempDirectory.resolve("projects.tsv")));
        catalog.create("P-1", "First", "", null, null);

        assertThrows(IllegalArgumentException.class,
                () -> catalog.create("P-1", "Duplicate", "", null, null));
    }

    @Test
    void reloadsSavedProjectsAndTeams() {
        Path file = tempDirectory.resolve("projects.tsv");
        ProjectCatalog first = new ProjectCatalog(new ProjectRepository(file));
        Team team = new Team("Beta");
        team.addMember("Sam");
        team.addMember("Lee");
        first.create("P-2", "Persistent Project", "Saved description",
                team, LocalDate.of(2026, 7, 15));

        ProjectCatalog reloaded = new ProjectCatalog(new ProjectRepository(file));

        assertEquals(1, reloaded.listAll().size());
        var project = reloaded.findById("P-2").orElseThrow();
        assertEquals("Persistent Project", project.getTitle());
        assertEquals("Beta", project.getTeam().getName());
        assertEquals(java.util.List.of("Sam", "Lee"), project.getTeam().getMembers());
    }
}
