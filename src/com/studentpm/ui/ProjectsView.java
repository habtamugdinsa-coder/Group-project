package com.studentpm.ui;

import com.studentpm.model.Project;
import com.studentpm.model.Team;
import com.studentpm.services.ProjectCatalog;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.Optional;

public class ProjectsView extends BorderPane {
    private final ProjectCatalog catalog;
    private final StatusBar statusBar;
    private final ObservableList<Project> projects = FXCollections.observableArrayList();
    private final ListView<Project> list = new ListView<>(projects);
    private final TextField search = new TextField();
    private final VBox detail = new VBox(14);

    public ProjectsView(ProjectCatalog catalog, StatusBar statusBar) {
        this.catalog = catalog;
        this.statusBar = statusBar;
        getStyleClass().add("view");

        Label heading = new Label("Projects");
        heading.getStyleClass().add("page-title");
        Label subtitle = new Label("Create, update, search, and organize academic projects.");
        subtitle.getStyleClass().add("page-subtitle");
        VBox title = new VBox(4, heading, subtitle);

        search.setPromptText("Search projects...");
        search.getStyleClass().add("search-field");
        search.textProperty().addListener((obs, oldValue, value) -> refresh(value));

        Button add = new Button("+ New project");
        add.getStyleClass().addAll("button", "primary");
        add.setOnAction(event -> openEditor(null));

        HBox toolbar = new HBox(12, search, add);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(search, Priority.ALWAYS);

        VBox left = new VBox(12, title, toolbar, list);
        left.getStyleClass().add("project-list");
        left.setPadding(new Insets(24));
        VBox.setVgrow(list, Priority.ALWAYS);

        detail.getStyleClass().add("detail-pane");
        detail.setPadding(new Insets(24));
        detail.setPrefWidth(390);

        list.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, project) ->
                showDetails(project));
        list.setCellFactory(view -> new ProjectListCell());

        setLeft(left);
        setCenter(detail);
        refresh("");
    }

    private void refresh(String query) {
        projects.setAll(catalog.search(query));
        if (projects.isEmpty()) {
            showEmpty(query);
        } else if (list.getSelectionModel().getSelectedItem() == null) {
            list.getSelectionModel().selectFirst();
        } else {
            Project selected = list.getSelectionModel().getSelectedItem();
            Optional<Project> refreshed = catalog.findById(selected.getId());
            refreshed.ifPresent(project -> showDetails(project));
        }
    }

    private void showEmpty(String query) {
        detail.getChildren().clear();
        Label icon = new Label(query == null || query.isBlank() ? "0" : "?");
        icon.getStyleClass().add("empty-icon");
        Label title = new Label(query == null || query.isBlank() ? "No projects yet" : "No matching projects");
        title.getStyleClass().add("empty-title");
        Label copy = new Label(query == null || query.isBlank()
                ? "Create the first project to start organizing your team."
                : "Try a title, description, or project ID.");
        copy.getStyleClass().add("empty-copy");
        copy.setWrapText(true);
        detail.getChildren().addAll(icon, title, copy);
        detail.setAlignment(Pos.CENTER);
    }

    private void showDetails(Project project) {
        if (project == null) return;
        detail.setAlignment(Pos.TOP_LEFT);
        detail.getChildren().clear();

        Label overline = new Label(project.getId());
        overline.getStyleClass().add("detail-overline");
        Label title = new Label(project.getTitle());
        title.getStyleClass().add("detail-title");
        title.setWrapText(true);

        Label descriptionLabel = new Label("DESCRIPTION");
        descriptionLabel.getStyleClass().add("field-label");
        Label description = new Label(project.getDescription().isBlank()
                ? "No description provided." : project.getDescription());
        description.getStyleClass().add("detail-copy");
        description.setWrapText(true);

        VBox teamCard = new VBox(4);
        teamCard.getStyleClass().add("info-card");
        Label teamLabel = new Label("TEAM");
        teamLabel.getStyleClass().add("field-label");
        Label teamName = new Label(project.getTeam() == null ? "No team assigned" : project.getTeam().getName());
        teamName.getStyleClass().add("info-value");
        teamCard.getChildren().addAll(teamLabel, teamName);
        if (project.getTeam() != null) {
            Label members = new Label(project.getTeam().getMembers().isEmpty()
                    ? "No team members"
                    : String.join(", ", project.getTeam().getMembers()));
            members.setWrapText(true);
            members.getStyleClass().add("detail-copy");
            teamCard.getChildren().add(members);
        }

        VBox deadlineCard = new VBox(4);
        deadlineCard.getStyleClass().add("info-card");
        Label deadlineLabel = new Label("DEADLINE");
        deadlineLabel.getStyleClass().add("field-label");
        Label deadline = new Label(project.getDeadline() == null
                ? "Not set" : project.getDeadline().toString());
        deadline.getStyleClass().add("info-value");
        deadlineCard.getChildren().addAll(deadlineLabel, deadline);

        HBox actions = new HBox(8);
        Button edit = new Button("Edit");
        edit.getStyleClass().addAll("button", "secondary");
        edit.setOnAction(event -> openEditor(project));
        Button delete = new Button("Delete");
        delete.getStyleClass().addAll("button", "danger");
        delete.setOnAction(event -> deleteProject(project));
        actions.getChildren().addAll(edit, delete);

        detail.getChildren().addAll(overline, title, new Separator(),
                descriptionLabel, description, teamCard, deadlineCard, actions);
    }

    private void openEditor(Project existing) {
        Dialog<Project> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "New project" : "Edit project");
        dialog.setHeaderText(existing == null ? "Add project details" : "Update project details");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        TextField id = new TextField(existing == null ? "" : existing.getId());
        id.setPromptText("e.g. CS301");
        id.setDisable(existing != null);
        TextField title = new TextField(existing == null ? "" : existing.getTitle());
        TextArea description = new TextArea(existing == null ? "" : existing.getDescription());
        description.setPrefRowCount(4);
        TextField teamName = new TextField(existing == null || existing.getTeam() == null ? "" : existing.getTeam().getName());
        TextField members = new TextField(existing == null || existing.getTeam() == null
                ? "" : String.join(", ", existing.getTeam().getMembers()));
        DatePicker deadline = new DatePicker(existing == null ? null : existing.getDeadline());

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(12, 4, 12, 4));
        form.addRow(0, labeled("Project ID", id));
        form.addRow(1, labeled("Title", title));
        form.addRow(2, labeled("Description", description));
        form.addRow(3, labeled("Team name", teamName));
        form.addRow(4, labeled("Members (comma-separated)", members));
        form.addRow(5, labeled("Deadline", deadline));
        dialog.getDialogPane().setContent(form);

        dialog.setResultConverter(button -> {
            if (button != ButtonType.OK) return null;
            try {
                Team team = null;
                if (!teamName.getText().trim().isEmpty()) {
                    team = existing != null && existing.getTeam() != null
                            ? existing.getTeam() : new Team(teamName.getText().trim());
                    team.setName(teamName.getText().trim());
                    if (existing == null) {
                        for (String member : members.getText().split(",")) {
                            if (!member.trim().isEmpty()) team.addMember(member.trim());
                        }
                    } else {
                        for (String current : team.getMembers().stream().toList()) team.removeMember(current);
                        for (String member : members.getText().split(",")) {
                            if (!member.trim().isEmpty()) team.addMember(member.trim());
                        }
                    }
                }

                if (existing == null) {
                    return catalog.create(id.getText(), title.getText(),
                            description.getText(), team, deadline.getValue());
                }
                return catalog.update(existing.getId(), title.getText(),
                        description.getText(), team, deadline.getValue());
            } catch (RuntimeException error) {
                statusBar.show(error.getMessage(), StatusBar.StatusType.ERROR);
                return null;
            }
        });

        Optional<Project> result = dialog.showAndWait();
        if (result.isPresent()) {
            refresh(search.getText());
            statusBar.show(existing == null ? "Project created." : "Project updated.",
                    StatusBar.StatusType.SUCCESS);
        }
    }

    private VBox labeled(String labelText, Control control) {
        Label label = new Label(labelText);
        label.getStyleClass().add("form-label");
        control.setMaxWidth(Double.MAX_VALUE);
        VBox box = new VBox(5, label, control);
        box.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(box, Priority.ALWAYS);
        VBox.setVgrow(control, Priority.ALWAYS);
        return box;
    }

    private void deleteProject(Project project) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete project");
        alert.setHeaderText("Delete " + project.getTitle() + "?");
        alert.setContentText("This removes the project from the in-memory catalog.");
        alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
        Optional<ButtonType> response = alert.showAndWait();
        if (response.orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                catalog.delete(project.getId());
                refresh(search.getText());
                statusBar.show("Project deleted.", StatusBar.StatusType.SUCCESS);
            } catch (RuntimeException error) {
                statusBar.show(error.getMessage(), StatusBar.StatusType.ERROR);
            }
        }
    }

    private static class ProjectListCell extends ListCell<Project> {
        @Override
        protected void updateItem(Project project, boolean empty) {
            super.updateItem(project, empty);
            if (empty || project == null) {
                setGraphic(null);
                setText(null);
            } else {
                VBox box = new VBox(3);
                Label title = new Label(project.getTitle());
                title.getStyleClass().add("project-card-title");
                Label meta = new Label(project.getId()
                        + (project.getTeam() == null ? "" : "  |  " + project.getTeam().getName()));
                meta.getStyleClass().add("project-card-meta");
                box.getChildren().addAll(title, meta);
                setGraphic(box);
            }
        }
    }

    private static String valueOrDash(LocalDate deadline) {
        return deadline == null ? "No deadline" : deadline.toString();
    }
}
