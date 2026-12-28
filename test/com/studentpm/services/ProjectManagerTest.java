package com.studentpm.services;

import com.studentpm.app.ConsoleApplication;
import com.studentpm.model.Deadline;
import com.studentpm.model.IndividualContributionReport;
import com.studentpm.model.ProgressReport;
import com.studentpm.model.Project;
import com.studentpm.model.Student;
import com.studentpm.model.Task;
import com.studentpm.model.TaskPriority;
import com.studentpm.model.TaskStatus;
import com.studentpm.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProjectManagerTest {
    @TempDir
    Path tempDirectory;

    @Test
    void createsProjectTeamAndOnlyAssignsTasksToTeamMembers() {
        ProjectManager manager = manager("assignment.tsv");
        manager.createProject("P-1", "Research", "Study plan", null);
        manager.createTeam("P-1", "Alpha");
        Student student = manager.addStudent("P-1", "S-1", "Amina");

        assertInstanceOf(User.class, student);
        assertEquals("Student", student.getRole());
        assertThrows(IllegalArgumentException.class,
                () -> manager.createTask("P-1", "T-1", "Write outline", "S-404",
                        deadline("2026-12-30"), TaskPriority.HIGH));

        Task task = manager.createTask("P-1", "T-1", "Write outline", "S-1",
                deadline("2026-12-30"), TaskPriority.HIGH);
        assertEquals(student, task.getAssignee().orElseThrow());
        assertThrows(IllegalStateException.class, () -> manager.removeStudent("P-1", "S-1"));
    }

    @Test
    void identifiesOverdueAndUpcomingDeadlinesAtBoundaries() {
        ProjectManager manager = manager("deadlines.tsv");
        LocalDate today = LocalDate.of(2026, 12, 27);
        manager.createProject("P-2", "Dates", "", null);
        manager.createTeam("P-2", "Beta");
        manager.addStudent("P-2", "S-2", "Sam");
        manager.createTask("P-2", "YESTERDAY", "Past", "S-2",
                new Deadline(today.minusDays(1)), TaskPriority.LOW);
        manager.createTask("P-2", "TODAY", "Due now", "S-2",
                new Deadline(today), TaskPriority.MEDIUM);
        manager.createTask("P-2", "DAY7", "Due in window", "S-2",
                new Deadline(today.plusDays(7)), TaskPriority.HIGH);
        manager.createTask("P-2", "DAY8", "Due later", "S-2",
                new Deadline(today.plusDays(8)), TaskPriority.LOW);
        manager.createTask("P-2", "DONE", "Completed before deadline", "S-2",
                new Deadline(today.plusDays(1)), TaskPriority.HIGH);
        manager.updateTaskStatus("P-2", "DONE", TaskStatus.COMPLETED);

        assertEquals(List.of("YESTERDAY"), manager.overdueTasks(today).stream().map(Task::getId).toList());
        assertEquals(List.of("TODAY", "DAY7"),
                manager.upcomingTasks(today).stream().map(Task::getId).toList());
    }

    @Test
    void calculatesProgressAndPriorityWeightedContribution() {
        ProjectManager manager = manager("reports.tsv");
        manager.createProject("P-3", "Report Project", "", null);
        manager.createTeam("P-3", "Gamma");
        manager.addStudent("P-3", "S-A", "Amina");
        manager.addStudent("P-3", "S-B", "Ben");
        manager.createTask("P-3", "T-HIGH", "High task", "S-A",
                deadline("2026-12-30"), TaskPriority.HIGH);
        manager.createTask("P-3", "T-LOW", "Low task", "S-B",
                deadline("2026-12-31"), TaskPriority.LOW);
        manager.createTask("P-3", "T-MED", "Ongoing task", "S-B",
                deadline("2027-01-02"), TaskPriority.MEDIUM);
        manager.updateTaskStatus("P-3", "T-HIGH", TaskStatus.COMPLETED);
        manager.updateTaskStatus("P-3", "T-LOW", TaskStatus.COMPLETED);
        manager.updateTaskStatus("P-3", "T-MED", TaskStatus.IN_PROGRESS);

        ProgressReport progress = manager.progressReport("P-3");
        assertEquals(3, progress.getTotalTasks());
        assertEquals(2, progress.getCount(TaskStatus.COMPLETED));
        assertEquals(1, progress.getCount(TaskStatus.IN_PROGRESS));
        assertEquals(100.0 * 2 / 3, progress.getCompletionPercentage().orElseThrow(), 0.001);

        List<IndividualContributionReport> reports = manager.contributionReports("P-3");
        assertEquals(75.0, reportFor(reports, "S-A").getContributionPercentage().orElseThrow(), 0.001);
        assertEquals(25.0, reportFor(reports, "S-B").getContributionPercentage().orElseThrow(), 0.001);
        assertEquals(2, reportFor(reports, "S-B").getAssignedTaskCount());
        assertEquals(1, reportFor(reports, "S-B").getCompletedTaskCount());
    }

    @Test
    void showsContributionUnavailableUntilAProjectHasCompletedWork() {
        ProjectManager manager = manager("not-available.tsv");
        manager.createProject("P-4", "No completed tasks", "", null);
        manager.createTeam("P-4", "Delta");
        manager.addStudent("P-4", "S-4", "Lee");
        manager.createTask("P-4", "T-4", "Not started", "S-4",
                deadline("2027-01-01"), TaskPriority.MEDIUM);

        assertTrue(manager.contributionReports("P-4").get(0)
                .getContributionPercentage().isEmpty());
    }

    @Test
    void persistsAllDomainDataAndReadsLegacyProjectRows() throws Exception {
        Path file = tempDirectory.resolve("roundtrip.tsv");
        ProjectManager manager = new ProjectManager(new TextFileProjectRepository(file));
        manager.createProject("P-5", "Persistent", "Description", deadline("2027-01-10"));
        manager.createTeam("P-5", "Epsilon");
        manager.addStudent("P-5", "S-5", "Mina");
        manager.createTask("P-5", "T-5", "Review proposal", "S-5",
                deadline("2026-12-30"), TaskPriority.HIGH);
        manager.updateTaskStatus("P-5", "T-5", TaskStatus.IN_PROGRESS);

        ProjectManager reloaded = new ProjectManager(new TextFileProjectRepository(file));
        Project project = reloaded.findProject("P-5").orElseThrow();
        Task task = project.getTasks().get(0);
        assertEquals("Epsilon", project.getTeam().getName());
        assertEquals("Mina", task.getAssignee().orElseThrow().getName());
        assertEquals(TaskPriority.HIGH, task.getPriority());
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
        assertEquals(LocalDate.of(2027, 1, 10), project.getDeadline().getDate());

        Path legacyFile = tempDirectory.resolve("legacy.tsv");
        String legacyRow = String.join("\t",
                encode("P-OLD"), encode("Legacy project"), encode("Old description"),
                encode("Old team"), encode(""), "1", encode("Ria"), "1",
                encode("T-OLD"), encode("Old task"), encode("2027-01-05"));
        Files.writeString(legacyFile, legacyRow, StandardCharsets.UTF_8);
        ProjectManager legacy = new ProjectManager(new TextFileProjectRepository(legacyFile));
        Project oldProject = legacy.findProject("P-OLD").orElseThrow();
        assertEquals("Ria", oldProject.getTeam().getMembers().get(0).getName());
        assertTrue(oldProject.getTasks().get(0).getAssignee().isEmpty());
        assertEquals(TaskStatus.NOT_STARTED, oldProject.getTasks().get(0).getStatus());
    }

    @Test
    void rejectsMissingDataAndSurfacesDamagedFiles() throws Exception {
        ProjectManager manager = manager("validation.tsv");
        assertThrows(IllegalArgumentException.class,
                () -> manager.createProject("P-6", " ", "", null));
        manager.createProject("P-6", "Valid", "", null);
        manager.createTeam("P-6", "Zeta");
        manager.addStudent("P-6", "S-6", "Tariq");
        assertThrows(IllegalArgumentException.class,
                () -> manager.createTask("P-6", "T-6", "Task", "S-6", null, TaskPriority.LOW));
        assertThrows(IllegalArgumentException.class,
                () -> manager.createTask("P-6", "T-6", "Task", "S-6",
                        deadline("2027-01-01"), null));

        Path damaged = tempDirectory.resolve("damaged.tsv");
        Files.writeString(damaged, "V2\tbad", StandardCharsets.UTF_8);
        assertThrows(ProjectPersistenceException.class,
                () -> new ProjectManager(new TextFileProjectRepository(damaged)));
    }

    @Test
    void restoresTaskAfterPersistenceFailure() {
        InMemoryRepository repository = new InMemoryRepository();
        ProjectManager manager = new ProjectManager(repository);
        manager.createProject("P-7", "Rollback", "", null);
        manager.createTeam("P-7", "Eta");
        manager.addStudent("P-7", "S-7", "Jo");
        repository.failNextSave = true;

        assertThrows(ProjectPersistenceException.class,
                () -> manager.createTask("P-7", "T-7", "Unsaved", "S-7",
                        deadline("2027-01-01"), TaskPriority.MEDIUM));
        assertTrue(manager.listTasks("P-7").isEmpty());
    }

    @Test
    void consoleHandlesInvalidMenuInputAndEndOfInput() throws Exception {
        ProjectManager manager = manager("console.tsv");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleApplication app = new ConsoleApplication(manager,
                new ByteArrayInputStream("invalid\n0\n".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(output, true, StandardCharsets.UTF_8));

        app.run();

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Choose one of the listed options."));
        assertTrue(text.contains("Goodbye."));
    }

    @Test
    void consoleCanCreateAssignTrackReportAndPersistTasks() throws Exception {
        Path file = tempDirectory.resolve("console-demo.tsv");
        ProjectManager manager = new ProjectManager(new TextFileProjectRepository(file));
        String tomorrow = LocalDate.now().plusDays(1).toString();
        String inTwoDays = LocalDate.now().plusDays(2).toString();
        String inThreeDays = LocalDate.now().plusDays(3).toString();
        String input = String.join("\n",
                "2", "P-CLI", "Console Demo", "End-to-end run", "",
                "3", "P-CLI", "2",
                "1", "Demo Team",
                "2", "S-A", "Alice",
                "2", "S-B", "Bob",
                "0",
                "3", "T-H", "High task", "S-A", tomorrow, "3",
                "3", "T-L", "Low task", "S-B", inTwoDays, "1",
                "3", "T-M", "Ongoing task", "S-A", inThreeDays, "2",
                "5", "T-H", "3",
                "5", "T-L", "3",
                "5", "T-M", "2",
                "0",
                "6", "P-CLI",
                "7", "P-CLI",
                "4",
                "0") + "\n";
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleApplication app = new ConsoleApplication(manager,
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(output, true, StandardCharsets.UTF_8));

        app.run();

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Completion: 66.7%"));
        assertTrue(text.contains("Alice [S-A] | assigned: 2 | completed: 1 | weighted contribution: 75.0%"));
        assertTrue(text.contains("Bob [S-B] | assigned: 1 | completed: 1 | weighted contribution: 25.0%"));
        assertTrue(text.contains("Upcoming tasks (due today through 7 days ahead):"));
        assertTrue(text.contains("Ongoing task"));
        assertTrue(text.contains("Goodbye."));
        assertEquals(3, new ProjectManager(new TextFileProjectRepository(file))
                .listTasks("P-CLI").size());
    }

    @Test
    void restoresProjectDetailsWhenPersistenceFails() {
        InMemoryRepository repository = new InMemoryRepository();
        ProjectManager manager = new ProjectManager(repository);

        manager.createProject("P-8", "Original title", "Original description", null);

        repository.failNextSave = true;

        assertThrows(ProjectPersistenceException.class,
                () -> manager.updateProject(
                        "P-8", "Changed title", "Changed description", null));

        Project restored = manager.findProject("P-8").orElseThrow();
        assertEquals("Original title", restored.getTitle());
        assertEquals("Original description", restored.getDescription());
    }
    @Test
    void restoresDeletedProjectWhenPersistenceFails() {
        InMemoryRepository repository = new InMemoryRepository();
        ProjectManager manager = new ProjectManager(repository);

        manager.createProject("P-9", "Keep this project", "", null);

        repository.failNextSave = true;

        assertThrows(ProjectPersistenceException.class,
                () -> manager.deleteProject("P-9"));

        assertTrue(manager.findProject("P-9").isPresent());
    }
    @Test
    void removesNewTeamWhenPersistenceFails() {
        InMemoryRepository repository = new InMemoryRepository();
        ProjectManager manager = new ProjectManager(repository);

        Project project = manager.createProject("P-10", "Team rollback", "", null);

        repository.failNextSave = true;

        assertThrows(ProjectPersistenceException.class,
                () -> manager.createTeam("P-10", "Temporary Team"));

        assertNull(project.getTeam());
    }
    @Test
    void restoresTeamNameWhenRenamePersistenceFails() {
        InMemoryRepository repository = new InMemoryRepository();
        ProjectManager manager = new ProjectManager(repository);

        manager.createProject("P-11", "Rename rollback", "", null);
        manager.createTeam("P-11", "Original Team");

        repository.failNextSave = true;

        assertThrows(ProjectPersistenceException.class,
                () -> manager.renameTeam("P-11", "Changed Team"));

        assertEquals("Original Team",
                manager.findProject("P-11").orElseThrow().getTeam().getName());
    }
    @Test
    void removesNewStudentWhenPersistenceFails() {
        InMemoryRepository repository = new InMemoryRepository();
        ProjectManager manager = new ProjectManager(repository);

        manager.createProject("P-12", "Student rollback", "", null);
        manager.createTeam("P-12", "Team");

        repository.failNextSave = true;

        assertThrows(ProjectPersistenceException.class,
                () -> manager.addStudent("P-12", "S-12", "New Student"));

        assertTrue(manager.findProject("P-12").orElseThrow()
                .getTeam().getMembers().isEmpty());
    }
    @Test
    void restoresRemovedStudentWhenPersistenceFails() {
        InMemoryRepository repository = new InMemoryRepository();
        ProjectManager manager = new ProjectManager(repository);

        manager.createProject("P-13", "Removal rollback", "", null);
        manager.createTeam("P-13", "Team");
        manager.addStudent("P-13", "S-13", "Existing Student");

        repository.failNextSave = true;

        assertThrows(ProjectPersistenceException.class,
                () -> manager.removeStudent("P-13", "S-13"));

        assertTrue(manager.findProject("P-13").orElseThrow()
                .getTeam().findMember("S-13").isPresent());
    }
    private ProjectManager manager(String fileName) {
        return new ProjectManager(new TextFileProjectRepository(tempDirectory.resolve(fileName)));
    }

    private static Deadline deadline(String date) {
        return new Deadline(LocalDate.parse(date));
    }

    private static IndividualContributionReport reportFor(
            List<IndividualContributionReport> reports, String studentId) {
        return reports.stream()
                .filter(report -> report.getStudent().getId().equals(studentId))
                .findFirst()
                .orElseThrow();
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static final class InMemoryRepository implements ProjectRepository {
        private final List<Project> projects = new ArrayList<>();
        private boolean failNextSave;

        @Override
        public List<Project> load() {
            return new ArrayList<>(projects);
        }

        @Override
        public void save(List<Project> updatedProjects) {
            if (failNextSave) {
                failNextSave = false;
                throw new ProjectPersistenceException("Test save failure.", new IOException("failure"));
            }
            projects.clear();
            projects.addAll(updatedProjects);
        }
    }
}
