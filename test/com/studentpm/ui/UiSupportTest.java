package com.studentpm.ui;

import com.studentpm.model.Deadline;
import com.studentpm.model.TaskPriority;
import com.studentpm.model.TaskStatus;
import com.studentpm.services.ProjectManager;
import com.studentpm.services.TextFileProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UiSupportTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void screenSnapshotsReflectCurrentProjectTaskAndReportData() {
        ProjectManager manager = new ProjectManager(
                new TextFileProjectRepository(temporaryDirectory.resolve("ui-snapshot.tsv")));
        LocalDate today = LocalDate.now();
        manager.createProject("UI-1", "UI project", "For screen data", new Deadline(today.plusDays(14)));
        manager.createTeam("UI-1", "Blue team");
        manager.addStudent("UI-1", "ST-1", "Amina");
        manager.createTask("UI-1", "T-1", "Upcoming task", "ST-1",
                new Deadline(today.plusDays(2)), TaskPriority.HIGH);
        manager.createTask("UI-1", "T-2", "Completed task", "ST-1",
                new Deadline(today.minusDays(1)), TaskPriority.LOW);
        manager.updateTaskStatus("UI-1", "T-1", TaskStatus.IN_PROGRESS);
        manager.updateTaskStatus("UI-1", "T-2", TaskStatus.COMPLETED);

        UiSupport.ProjectRow project = UiSupport.projectRows(manager).get(0);
        UiSupport.TaskWorkspace tasks = UiSupport.taskWorkspace(manager, "UI-1");
        UiSupport.DashboardSnapshot dashboard = UiSupport.dashboardSnapshot(manager);
        UiSupport.DeadlineSnapshot deadlines = UiSupport.deadlineSnapshot(manager);
        UiSupport.ReportSnapshot report = UiSupport.reportSnapshot(manager, "UI-1");

        assertEquals("Blue team", project.team());
        assertEquals(2, project.taskCount());
        assertEquals("Amina", tasks.members().get(0).name());
        assertEquals("Amina (ST-1)", tasks.tasks().stream()
                .filter(task -> task.id().equals("T-1")).findFirst().orElseThrow().assigneeName());
        assertEquals(TaskStatus.IN_PROGRESS, tasks.tasks().stream()
                .filter(task -> task.id().equals("T-1")).findFirst().orElseThrow().status());
        assertEquals(1, dashboard.upcomingCount());
        assertEquals(0, dashboard.overdueCount());
        assertEquals("T-1", deadlines.upcoming().get(0).taskId());
        assertEquals(1, report.completed());
        assertEquals(50.0, report.completion().orElseThrow(), 0.001);
        assertEquals("100.0%", report.contributions().get(0).contribution());
    }
}
