package com.studentpm.ui;

import com.studentpm.model.IndividualContributionReport;
import com.studentpm.model.Project;
import com.studentpm.model.ProgressReport;
import com.studentpm.model.Student;
import com.studentpm.model.Task;
import com.studentpm.model.TaskPriority;
import com.studentpm.model.TaskStatus;
import com.studentpm.model.Team;
import com.studentpm.services.ProjectManager;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.beans.property.ReadOnlyStringWrapper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.Supplier;

final class UiSupport {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault());

    private UiSupport() {}

    static String date(LocalDate date) {
        return date == null ? "Not set" : DATE_FORMAT.format(date);
    }

    static String percent(OptionalDouble percent) {
        return percent.isEmpty() ? "Not available yet"
                : String.format(Locale.ROOT, "%.1f%%", percent.getAsDouble());
    }

    static List<ProjectChoice> projectChoices(ProjectManager manager) {
        return manager.listProjects().stream()
                .map(project -> new ProjectChoice(project.getId(), project.getTitle()))
                .toList();
    }

    static List<ProjectRow> projectRows(ProjectManager manager) {
        return manager.listProjects().stream()
                .map(project -> new ProjectRow(
                        project.getId(), project.getTitle(), project.getDescription(),
                        project.getDeadline() == null ? null : project.getDeadline().getDate(),
                        project.getTeam() == null ? "No team" : project.getTeam().getName(),
                        project.getTasks().size()))
                .toList();
    }

    static TeamSnapshot teamSnapshot(ProjectManager manager, String projectId) {
        Project project = requireProject(manager, projectId);
        Team team = project.getTeam();
        if (team == null) return new TeamSnapshot(false, "", List.of());
        return new TeamSnapshot(true, team.getName(), team.getMembers().stream()
                .map(student -> new MemberRow(student.getId(), student.getName()))
                .toList());
    }

    static TaskWorkspace taskWorkspace(ProjectManager manager, String projectId) {
        Project project = requireProject(manager, projectId);
        List<MemberRow> members = project.getTeam() == null ? List.of()
                : project.getTeam().getMembers().stream()
                        .map(student -> new MemberRow(student.getId(), student.getName()))
                        .toList();
        List<TaskRow> tasks = manager.listTasks(projectId).stream()
                .map(UiSupport::taskRow)
                .toList();
        return new TaskWorkspace(members, tasks);
    }

    static DeadlineSnapshot deadlineSnapshot(ProjectManager manager) {
        LocalDate today = LocalDate.now();
        return new DeadlineSnapshot(
                deadlineRows(manager, manager.upcomingTasks(today)),
                deadlineRows(manager, manager.overdueTasks(today)));
    }

    static DashboardSnapshot dashboardSnapshot(ProjectManager manager) {
        List<Project> projects = manager.listProjects();
        int taskCount = projects.stream().mapToInt(project -> project.getTasks().size()).sum();
        int completed = (int) projects.stream().flatMap(project -> project.getTasks().stream())
                .filter(task -> task.getStatus() == TaskStatus.COMPLETED).count();
        LocalDate today = LocalDate.now();
        List<DeadlineRow> upcoming = deadlineRows(manager, manager.upcomingTasks(today));
        return new DashboardSnapshot(
                projects.size(), taskCount, completed, upcoming.size(),
                manager.overdueTasks(today).size(), upcoming.stream().limit(5).toList());
    }

    static ReportSnapshot reportSnapshot(ProjectManager manager, String projectId) {
        ProgressReport progress = manager.progressReport(projectId);
        List<ContributionRow> contributions = manager.contributionReports(projectId).stream()
                .map(UiSupport::contributionRow)
                .toList();
        return new ReportSnapshot(
                progress.getTotalTasks(),
                progress.getCount(TaskStatus.NOT_STARTED),
                progress.getCount(TaskStatus.IN_PROGRESS),
                progress.getCount(TaskStatus.COMPLETED),
                progress.getCompletionPercentage(),
                contributions);
    }

    static GridPane formGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);
        grid.setPadding(new Insets(4, 2, 4, 2));
        ColumnConstraints label = new ColumnConstraints();
        label.setMinWidth(115);
        ColumnConstraints input = new ColumnConstraints();
        input.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(label, input);
        return grid;
    }

    static void addFormRow(GridPane grid, int row, String text, Node control) {
        Label label = new Label(text);
        label.getStyleClass().add("form-label");
        label.setLabelFor(control);
        grid.add(label, 0, row);
        grid.add(control, 1, row);
        GridPane.setHgrow(control, Priority.ALWAYS);
    }

    static TextField textField(String prompt, String accessibleText) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setAccessibleText(accessibleText);
        return field;
    }

    static VBox page(String title, String subtitle, Node content) {
        Label heading = new Label(title);
        heading.getStyleClass().add("page-title");
        Label description = new Label(subtitle);
        description.getStyleClass().add("page-subtitle");
        description.setWrapText(true);
        VBox header = new VBox(4, heading, description);
        header.getStyleClass().add("page-header");
        VBox page = new VBox(20, header, content);
        page.getStyleClass().add("page");
        VBox.setVgrow(content, Priority.ALWAYS);
        return page;
    }

    static VBox emptyState(String title, String detail) {
        Label heading = new Label(title);
        heading.getStyleClass().add("empty-title");
        Label message = new Label(detail);
        message.getStyleClass().add("page-subtitle");
        message.setWrapText(true);
        VBox state = new VBox(8, heading, message);
        state.setPadding(new Insets(30));
        state.getStyleClass().add("empty-state");
        return state;
    }

    static <T> TableView<T> table(String accessibleText) {
        TableView<T> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Nothing to show yet."));
        table.setAccessibleText(accessibleText);
        return table;
    }

    static <S> TableColumn<S, String> column(
            String title, Function<S, String> value, double preferredWidth) {
        TableColumn<S, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        column.setPrefWidth(preferredWidth);
        return column;
    }

    static <T> Optional<T> showFormDialog(
            Window owner, String title, String heading, Node form, Supplier<T> createResult) {
        Dialog<T> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(heading);
        dialog.initOwner(owner);

        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        Label validation = new Label();
        validation.getStyleClass().add("error-text");
        validation.setWrapText(true);
        VBox content = new VBox(12, form, validation);
        content.setPadding(new Insets(8, 4, 4, 4));
        dialog.getDialogPane().setContent(content);

        AtomicReference<T> result = new AtomicReference<>();
        Node saveButton = dialog.getDialogPane().lookupButton(save);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                result.set(createResult.get());
                validation.setText("");
            } catch (IllegalArgumentException error) {
                validation.setText(error.getMessage());
                event.consume();
            }
        });
        dialog.setResultConverter(button -> button == save ? result.get() : null);
        return dialog.showAndWait();
    }

    static boolean confirm(Window owner, String heading, String detail) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        if (owner != null) alert.initOwner(owner);
        alert.setTitle("Confirm action");
        alert.setHeaderText(heading);
        alert.setContentText(detail);
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        return alert.showAndWait().filter(ButtonType.YES::equals).isPresent();
    }

    static void showError(Window owner, String heading, RuntimeException error) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        if (owner != null) alert.initOwner(owner);
        alert.setTitle("Action could not be completed");
        alert.setHeaderText(heading);
        String detail = error.getMessage();
        alert.setContentText(detail == null || detail.isBlank()
                ? "Check the entered information and saved-data file, then try again."
                : detail);
        alert.showAndWait();
    }

    static void showInfo(Window owner, String heading, String detail) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        if (owner != null) alert.initOwner(owner);
        alert.setTitle("Student Project Manager");
        alert.setHeaderText(heading);
        alert.setContentText(detail);
        alert.showAndWait();
    }

    private static Project requireProject(ProjectManager manager, String projectId) {
        return manager.findProject(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));
    }

    private static TaskRow taskRow(Task task) {
        String assigneeId = task.getAssignee().map(Student::getId).orElse("");
        String assigneeName = task.getAssignee().map(student ->
                student.getName() + " (" + student.getId() + ")").orElse("Unassigned");
        return new TaskRow(task.getId(), task.getTitle(), assigneeId, assigneeName,
                task.getDeadline().getDate(), task.getPriority(), task.getStatus());
    }

    private static List<DeadlineRow> deadlineRows(ProjectManager manager, List<Task> tasks) {
        return tasks.stream().map(task -> {
            Project project = requireProject(manager, task.getProjectId());
            return new DeadlineRow(project.getId(), project.getTitle(), task.getId(), task.getTitle(),
                    task.getAssignee().map(student -> student.getName() + " (" + student.getId() + ")")
                            .orElse("Unassigned"),
                    task.getDeadline().getDate(), task.getStatus());
        }).toList();
    }

    private static ContributionRow contributionRow(IndividualContributionReport report) {
        return new ContributionRow(
                report.getStudent().getId(), report.getStudent().getName(),
                report.getAssignedTaskCount(), report.getCompletedTaskCount(),
                percent(report.getContributionPercentage()));
    }

    record ProjectChoice(String id, String title) {
        @Override public String toString() { return title + " (" + id + ")"; }
    }

    record ProjectRow(String id, String title, String description, LocalDate deadline,
                      String team, int taskCount) {}
    record MemberRow(String id, String name) {}
    record TeamSnapshot(boolean hasTeam, String name, List<MemberRow> members) {}
    record TaskRow(String id, String title, String assigneeId, String assigneeName,
                   LocalDate deadline, TaskPriority priority, TaskStatus status) {}
    record TaskWorkspace(List<MemberRow> members, List<TaskRow> tasks) {}
    record DeadlineRow(String projectId, String projectTitle, String taskId, String title,
                       String assignee, LocalDate deadline, TaskStatus status) {}
    record DeadlineSnapshot(List<DeadlineRow> upcoming, List<DeadlineRow> overdue) {}
    record DashboardSnapshot(int projectCount, int taskCount, int completedTaskCount,
                             int upcomingCount, int overdueCount, List<DeadlineRow> upcoming) {}
    record ContributionRow(String studentId, String studentName, int assigned, int completed,
                           String contribution) {}
    record ReportSnapshot(int totalTasks, int notStarted, int inProgress, int completed,
                         OptionalDouble completion, List<ContributionRow> contributions) {}
}
