package com.studentpm.ui;

import com.studentpm.model.Deadline;
import com.studentpm.model.TaskPriority;
import com.studentpm.model.TaskStatus;
import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

final class TasksView extends VBox implements WorkspaceView.RefreshablePage {
    private final ProjectTaskQueue operations;
    private final StringProperty selectedProjectId;
    private final Consumer<String> status;
    private final TableView<UiSupport.TaskRow> table = UiSupport.table("Tasks for the active project");
    private final Button create = new Button("New task");
    private final Button edit = new Button("Edit");
    private final Button changeStatus = new Button("Change status");
    private final Button delete = new Button("Delete");
    private List<UiSupport.MemberRow> members = List.of();

    TasksView(ProjectTaskQueue operations, StringProperty selectedProjectId, Consumer<String> status) {
        this.operations = operations;
        this.selectedProjectId = selectedProjectId;
        this.status = status;
        getStyleClass().add("page");

        table.getColumns().addAll(
                UiSupport.column("ID", UiSupport.TaskRow::id, 90),
                UiSupport.column("Task", UiSupport.TaskRow::title, 210),
                UiSupport.column("Assignee", UiSupport.TaskRow::assigneeName, 160),
                UiSupport.column("Due date", row -> UiSupport.date(row.deadline()), 125),
                UiSupport.column("Priority", row -> row.priority().getLabel(), 100),
                UiSupport.column("Status", row -> row.status().getLabel(), 125));

        create.getStyleClass().add("primary-button");
        create.setOnAction(event -> createTask());
        edit.setOnAction(event -> editTask());
        changeStatus.setOnAction(event -> updateStatus());
        delete.getStyleClass().add("danger-button");
        delete.setOnAction(event -> deleteTask());
        edit.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        delete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        table.getSelectionModel().selectedItemProperty().addListener((observable, old, row) -> {
            changeStatus.setDisable(row == null || row.assigneeId().isEmpty());
        });

        HBox actions = new HBox(9, create, edit, changeStatus, delete);
        actions.setAlignment(Pos.CENTER_LEFT);
        Label heading = new Label("Tasks");
        heading.getStyleClass().add("page-title");
        Label subtitle = new Label(
                "Assign work to team members, set priorities and deadlines, and track each task's status.");
        subtitle.getStyleClass().add("page-subtitle");
        subtitle.setWrapText(true);
        VBox header = new VBox(4, heading, subtitle);
        header.getStyleClass().add("page-header");
        VBox card = new VBox(12, actions, table);
        card.getStyleClass().add("content-card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);
        getChildren().addAll(header, card);
    }

    @Override
    public VBox view() {
        return this;
    }

    @Override
    public void refresh() {
        String projectId = selectedProjectId.get();
        if (projectId == null) {
            members = List.of();
            table.getItems().clear();
            create.setDisable(true);
            table.setPlaceholder(UiSupport.emptyState(
                    "Choose a project", "Select a project above to view and manage its tasks."));
            status.accept("Select a project to manage tasks");
            return;
        }
        members = List.of();
        table.getItems().clear();
        create.setDisable(true);
        status.accept("Loading tasks...");
        operations.submit(manager -> UiSupport.taskWorkspace(manager, projectId), workspace -> {
            members = workspace.members();
            table.getItems().setAll(workspace.tasks());
            create.setDisable(members.isEmpty());
            table.setPlaceholder(UiSupport.emptyState(
                    members.isEmpty() ? "Add a team member first" : "No tasks yet",
                    members.isEmpty()
                            ? "Create a team and add a student before assigning tasks."
                            : "Create a task and assign it to a member of this project's team."));
            status.accept(workspace.tasks().size() + " task(s)");
        }, error -> showError("Could not load tasks", error));
    }

    private void createTask() {
        String projectId = selectedProjectId.get();
        if (projectId == null || members.isEmpty()) return;
        showTaskDialog(null).ifPresent(form -> operations.submit(manager -> {
            manager.createTask(projectId, form.id(), form.title(), form.assigneeId(),
                    new Deadline(form.deadline()), form.priority());
            return null;
        }, ignored -> {
            status.accept("Task created and saved");
            refresh();
        }, error -> showError("Could not create task", error)));
    }

    private void editTask() {
        String projectId = selectedProjectId.get();
        UiSupport.TaskRow task = table.getSelectionModel().getSelectedItem();
        if (projectId == null || task == null) return;
        showTaskDialog(task).ifPresent(form -> operations.submit(manager -> {
            manager.updateTask(projectId, task.id(), form.title(), form.assigneeId(),
                    new Deadline(form.deadline()), form.priority(), form.status());
            return null;
        }, ignored -> {
            status.accept("Task updated and saved");
            refresh();
        }, error -> showError("Could not update task", error)));
    }

    private void updateStatus() {
        String projectId = selectedProjectId.get();
        UiSupport.TaskRow task = table.getSelectionModel().getSelectedItem();
        if (projectId == null || task == null || task.assigneeId().isEmpty()) return;
        ComboBox<TaskStatus> statusChoice = new ComboBox<>();
        statusChoice.getItems().setAll(TaskStatus.values());
        configureDisplay(statusChoice, TaskStatus::getLabel);
        statusChoice.getSelectionModel().select(task.status());
        statusChoice.setAccessibleText("New task status");
        GridPane grid = UiSupport.formGrid();
        UiSupport.addFormRow(grid, 0, "Status", statusChoice);
        UiSupport.showFormDialog(getScene().getWindow(), "Change task status",
                "Choose the task's new status", grid, () -> {
                    if (statusChoice.getValue() == null) {
                        throw new IllegalArgumentException("Select a task status.");
                    }
                    return statusChoice.getValue();
                }).ifPresent(newStatus -> operations.submit(
                        manager -> manager.updateTaskStatus(projectId, task.id(), newStatus),
                        ignored -> {
                            status.accept("Task status updated and saved");
                            refresh();
                        }, error -> showError("Could not update task status", error)));
    }

    private void deleteTask() {
        String projectId = selectedProjectId.get();
        UiSupport.TaskRow task = table.getSelectionModel().getSelectedItem();
        if (projectId == null || task == null) return;
        if (!UiSupport.confirm(getScene().getWindow(), "Delete task " + task.title() + "?",
                "This task will be removed from the project.")) return;
        operations.submit(manager -> manager.deleteTask(projectId, task.id()), deleted -> {
            status.accept(deleted ? "Task deleted and saved" : "Task was already removed");
            refresh();
        }, error -> showError("Could not delete task", error));
    }

    private java.util.Optional<TaskForm> showTaskDialog(UiSupport.TaskRow existing) {
        boolean editing = existing != null;
        TextField id = UiSupport.textField("e.g. TASK-12", "Task ID");
        id.setText(editing ? existing.id() : "");
        id.setDisable(editing);
        TextField title = UiSupport.textField("Task title", "Task title");
        title.setText(editing ? existing.title() : "");

        ComboBox<UiSupport.MemberRow> assignee = new ComboBox<>();
        assignee.getItems().setAll(members);
        configureDisplay(assignee, member -> member.name() + " (" + member.id() + ")");
        assignee.setPromptText("Choose team member");
        assignee.setAccessibleText("Assign task to a team member");
        if (editing) {
            members.stream().filter(member -> member.id().equals(existing.assigneeId())).findFirst()
                    .ifPresent(assignee.getSelectionModel()::select);
        }

        DatePicker deadline = new DatePicker(editing ? existing.deadline() : null);
        deadline.setPromptText("Required");
        deadline.setAccessibleText("Task deadline");
        ComboBox<TaskPriority> priority = new ComboBox<>();
        priority.getItems().setAll(TaskPriority.values());
        configureDisplay(priority, TaskPriority::getLabel);
        priority.setPromptText("Choose priority");
        priority.setAccessibleText("Task priority");
        if (editing) priority.getSelectionModel().select(existing.priority());
        ComboBox<TaskStatus> taskStatus = new ComboBox<>();
        taskStatus.getItems().setAll(TaskStatus.values());
        configureDisplay(taskStatus, TaskStatus::getLabel);
        taskStatus.setAccessibleText("Task status");
        if (editing) taskStatus.getSelectionModel().select(existing.status());

        GridPane grid = UiSupport.formGrid();
        UiSupport.addFormRow(grid, 0, "Task ID", id);
        UiSupport.addFormRow(grid, 1, "Title", title);
        UiSupport.addFormRow(grid, 2, "Assignee", assignee);
        UiSupport.addFormRow(grid, 3, "Deadline", deadline);
        UiSupport.addFormRow(grid, 4, "Priority", priority);
        if (editing) UiSupport.addFormRow(grid, 5, "Status", taskStatus);
        Label note = new Label("Tasks can only be assigned to students on this project's team.");
        note.getStyleClass().add("muted-text");
        VBox form = new VBox(10, grid, note);
        return UiSupport.showFormDialog(getScene().getWindow(),
                editing ? "Edit task" : "New task",
                editing ? "Update task details" : "Create and assign a task",
                form,
                () -> {
                    if (id.getText().isBlank()) throw new IllegalArgumentException("Task ID is required.");
                    if (title.getText().isBlank()) throw new IllegalArgumentException("Task title is required.");
                    if (assignee.getValue() == null) throw new IllegalArgumentException("Choose a team member.");
                    if (deadline.getValue() == null) throw new IllegalArgumentException("Task deadline is required.");
                    if (priority.getValue() == null) throw new IllegalArgumentException("Choose a priority.");
                    if (editing && taskStatus.getValue() == null) {
                        throw new IllegalArgumentException("Choose a task status.");
                    }
                    return new TaskForm(id.getText().trim(), title.getText().trim(),
                            assignee.getValue().id(), deadline.getValue(), priority.getValue(),
                            editing ? taskStatus.getValue() : TaskStatus.NOT_STARTED);
                });
    }

    private static <T> void configureDisplay(ComboBox<T> box, Function<T, String> display) {
        box.setConverter(new StringConverter<>() {
            @Override
            public String toString(T value) {
                return value == null ? "" : display.apply(value);
            }

            @Override
            public T fromString(String value) {
                return null;
            }
        });
        box.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : display.apply(item));
            }
        });
        box.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : display.apply(item));
            }
        });
    }

    private void showError(String title, RuntimeException error) {
        status.accept(title);
        UiSupport.showError(getScene() == null ? null : getScene().getWindow(), title, error);
    }

    private record TaskForm(String id, String title, String assigneeId, LocalDate deadline,
                            TaskPriority priority, TaskStatus status) {}
}
