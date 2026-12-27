package com.studentpm.ui;

import com.studentpm.model.Deadline;
import javafx.beans.property.StringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.function.Consumer;

final class ProjectsView extends VBox implements WorkspaceView.RefreshablePage {
    private final ProjectTaskQueue operations;
    private final StringProperty selectedProjectId;
    private final Consumer<String> projectsChanged;
    private final Consumer<String> selectProject;
    private final Consumer<String> status;
    private final TableView<UiSupport.ProjectRow> table =
            UiSupport.table("Academic projects");
    private final Button edit = new Button("Edit");
    private final Button delete = new Button("Delete");

    ProjectsView(ProjectTaskQueue operations, StringProperty selectedProjectId,
                 Consumer<String> projectsChanged, Consumer<String> selectProject,
                 Consumer<String> status) {
        this.operations = operations;
        this.selectedProjectId = selectedProjectId;
        this.projectsChanged = projectsChanged;
        this.selectProject = selectProject;
        this.status = status;
        getStyleClass().add("page");

        TableColumn<UiSupport.ProjectRow, String> id =
                UiSupport.column("ID", UiSupport.ProjectRow::id, 105);
        TableColumn<UiSupport.ProjectRow, String> title =
                UiSupport.column("Project", UiSupport.ProjectRow::title, 220);
        TableColumn<UiSupport.ProjectRow, String> team =
                UiSupport.column("Team", UiSupport.ProjectRow::team, 150);
        TableColumn<UiSupport.ProjectRow, String> deadline =
                UiSupport.column("Deadline", row -> UiSupport.date(row.deadline()), 130);
        TableColumn<UiSupport.ProjectRow, String> tasks =
                UiSupport.column("Tasks", row -> Integer.toString(row.taskCount()), 80);
        table.getColumns().addAll(id, title, team, deadline, tasks);

        Button create = new Button("New project");
        create.getStyleClass().add("primary-button");
        create.setOnAction(event -> createProject());
        edit.setOnAction(event -> editProject());
        delete.getStyleClass().add("danger-button");
        delete.setOnAction(event -> deleteProject());
        edit.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        delete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        HBox actions = new HBox(9, create, edit, delete);
        actions.setAlignment(Pos.CENTER_LEFT);

        table.getSelectionModel().selectedItemProperty().addListener((observable, old, row) -> {
            if (row != null) selectProject.accept(row.id());
        });
        Label heading = new javafx.scene.control.Label("Projects");
        heading.getStyleClass().add("page-title");
        javafx.scene.control.Label subtitle = new javafx.scene.control.Label(
                "Create projects, update their details, and set an optional project deadline.");
        subtitle.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, heading, subtitle);
        header.getStyleClass().add("page-header");
        VBox card = new VBox(12, actions, table);
        card.getStyleClass().add("content-card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);
        getChildren().addAll(header, card);

        selectedProjectId.addListener((observable, old, idValue) -> {
            if (idValue != null) selectTableRow(idValue);
        });
    }

    @Override
    public VBox view() {
        return this;
    }

    @Override
    public void refresh() {
        status.accept("Loading projects...");
        operations.submit(UiSupport::projectRows, rows -> {
            table.getItems().setAll(rows);
            String selected = selectedProjectId.get();
            if (selected != null) selectTableRow(selected);
            if (table.getSelectionModel().getSelectedItem() == null && !rows.isEmpty()) {
                table.getSelectionModel().selectFirst();
            }
            table.setPlaceholder(UiSupport.emptyState(
                    "No projects yet", "Create a project to start organizing a team's work."));
            status.accept(rows.isEmpty() ? "No projects yet" : rows.size() + " project(s)");
        }, error -> showError("Could not load projects", error));
    }

    private void createProject() {
        showProjectDialog(null).ifPresent(form -> operations.submit(manager -> {
            manager.createProject(form.id(), form.title(), form.description(),
                    form.deadline() == null ? null : new Deadline(form.deadline()));
            return form.id();
        }, id -> {
            status.accept("Project created and saved");
            projectsChanged.accept(id);
            refresh();
        }, error -> showError("Could not create project", error)));
    }

    private void editProject() {
        UiSupport.ProjectRow row = table.getSelectionModel().getSelectedItem();
        if (row == null) return;
        showProjectDialog(row).ifPresent(form -> operations.submit(manager -> {
            manager.updateProject(row.id(), form.title(), form.description(),
                    form.deadline() == null ? null : new Deadline(form.deadline()));
            return null;
        }, ignored -> {
            status.accept("Project updated and saved");
            projectsChanged.accept(row.id());
            refresh();
        }, error -> showError("Could not update project", error)));
    }

    private void deleteProject() {
        UiSupport.ProjectRow row = table.getSelectionModel().getSelectedItem();
        if (row == null || !UiSupport.confirm(getScene().getWindow(),
                "Delete " + row.title() + "?", "The project and its team and tasks will be removed.")) return;
        operations.submit(manager -> manager.deleteProject(row.id()), deleted -> {
            status.accept(deleted ? "Project deleted and saved" : "Project was already removed");
            projectsChanged.accept(null);
            refresh();
        }, error -> showError("Could not delete project", error));
    }

    private java.util.Optional<ProjectForm> showProjectDialog(UiSupport.ProjectRow existing) {
        boolean editing = existing != null;
        var grid = UiSupport.formGrid();
        var id = UiSupport.textField("e.g. BIO-204", "Project ID");
        id.setText(editing ? existing.id() : "");
        id.setDisable(editing);
        var title = UiSupport.textField("Project title", "Project title");
        title.setText(editing ? existing.title() : "");
        TextArea description = new TextArea(editing ? existing.description() : "");
        description.setPromptText("Short description (optional)");
        description.setAccessibleText("Project description");
        description.setWrapText(true);
        description.setPrefRowCount(3);
        DatePicker deadline = new DatePicker(editing ? existing.deadline() : null);
        deadline.setPromptText("Optional deadline");
        deadline.setAccessibleText("Optional project deadline");

        UiSupport.addFormRow(grid, 0, "Project ID", id);
        UiSupport.addFormRow(grid, 1, "Title", title);
        UiSupport.addFormRow(grid, 2, "Description", description);
        UiSupport.addFormRow(grid, 3, "Deadline", deadline);
        return UiSupport.showFormDialog(
                getScene().getWindow(),
                editing ? "Edit project" : "New project",
                editing ? "Update project details" : "Add an academic project",
                grid,
                () -> {
                    String projectId = id.getText().trim();
                    String projectTitle = title.getText().trim();
                    if (projectId.isEmpty()) throw new IllegalArgumentException("Project ID is required.");
                    if (projectTitle.isEmpty()) throw new IllegalArgumentException("Project title is required.");
                    return new ProjectForm(projectId, projectTitle,
                            description.getText().trim(), deadline.getValue());
                });
    }

    private void selectTableRow(String id) {
        table.getItems().stream().filter(row -> row.id().equals(id)).findFirst()
                .ifPresent(table.getSelectionModel()::select);
    }

    private void showError(String title, RuntimeException error) {
        status.accept(title);
        UiSupport.showError(getScene() == null ? null : getScene().getWindow(), title, error);
    }

    private record ProjectForm(String id, String title, String description, LocalDate deadline) {}
}
