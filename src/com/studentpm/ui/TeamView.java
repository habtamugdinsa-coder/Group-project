package com.studentpm.ui;

import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

final class TeamView extends VBox implements WorkspaceView.RefreshablePage {
    private final ProjectTaskQueue operations;
    private final StringProperty selectedProjectId;
    private final Consumer<String> status;
    private final TableView<UiSupport.MemberRow> members =
            UiSupport.table("Students on the selected project's team");
    private final Button teamAction = new Button("Create team");
    private final Button addMember = new Button("Add student");
    private final Button removeMember = new Button("Remove student");
    private boolean hasTeam;
    private String currentTeamName = "";

    TeamView(ProjectTaskQueue operations, StringProperty selectedProjectId, Consumer<String> status) {
        this.operations = operations;
        this.selectedProjectId = selectedProjectId;
        this.status = status;
        getStyleClass().add("page");

        var id = UiSupport.column("Student ID", UiSupport.MemberRow::id, 150);
        var name = UiSupport.column("Name", UiSupport.MemberRow::name, 250);
        members.getColumns().addAll(id, name);
        teamAction.getStyleClass().add("primary-button");
        addMember.setOnAction(event -> addStudent());
        removeMember.getStyleClass().add("danger-button");
        removeMember.disableProperty().bind(members.getSelectionModel().selectedItemProperty().isNull());
        removeMember.setOnAction(event -> removeStudent());
        teamAction.setOnAction(event -> editTeamName());
        HBox actions = new HBox(9, teamAction, addMember, removeMember);
        actions.setAlignment(Pos.CENTER_LEFT);

        Label heading = new Label("Team");
        heading.getStyleClass().add("page-title");
        Label subtitle = new Label("Build the project team and manage its student members.");
        subtitle.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, heading, subtitle);
        header.getStyleClass().add("page-header");
        VBox card = new VBox(12, actions, members);
        card.getStyleClass().add("content-card");
        VBox.setVgrow(members, Priority.ALWAYS);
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
            hasTeam = false;
            currentTeamName = "";
            members.getItems().clear();
            teamAction.setText("Create team");
            teamAction.setDisable(true);
            addMember.setDisable(true);
            members.setPlaceholder(UiSupport.emptyState(
                    "Choose a project", "Select a project above to manage its team."));
            status.accept("Select a project to manage its team");
            return;
        }
        members.getItems().clear();
        teamAction.setDisable(true);
        addMember.setDisable(true);
        status.accept("Loading team...");
        operations.submit(manager -> UiSupport.teamSnapshot(manager, projectId), snapshot -> {
            hasTeam = snapshot.hasTeam();
            currentTeamName = snapshot.name();
            teamAction.setDisable(false);
            teamAction.setText(hasTeam ? "Rename team" : "Create team");
            addMember.setDisable(!hasTeam);
            members.getItems().setAll(snapshot.members());
            members.setPlaceholder(UiSupport.emptyState(
                    hasTeam ? "No students yet" : "No team yet",
                    hasTeam ? "Add students so tasks can be assigned to them."
                            : "Create a team before adding students."));
            status.accept(hasTeam ? snapshot.name() + " · " + snapshot.members().size() + " student(s)"
                    : "This project does not have a team yet");
        }, error -> showError("Could not load team", error));
    }

    private void editTeamName() {
        String projectId = selectedProjectId.get();
        if (projectId == null) return;
        var name = UiSupport.textField("Team name", "Team name");
        name.setText(hasTeam ? currentTeamName : "");
        var grid = UiSupport.formGrid();
        UiSupport.addFormRow(grid, 0, "Team name", name);
        UiSupport.showFormDialog(getScene().getWindow(),
                hasTeam ? "Rename team" : "Create team",
                hasTeam ? "Update the team name" : "Create a team for this project",
                grid,
                () -> {
                    String value = name.getText().trim();
                    if (value.isEmpty()) throw new IllegalArgumentException("Team name is required.");
                    return value;
                }).ifPresent(value -> operations.submit(manager -> {
                    if (hasTeam) manager.renameTeam(projectId, value);
                    else manager.createTeam(projectId, value);
                    return null;
                }, ignored -> {
                    status.accept(hasTeam ? "Team renamed and saved" : "Team created and saved");
                    refresh();
                }, error -> showError("Could not save team", error)));
    }

    private void addStudent() {
        String projectId = selectedProjectId.get();
        if (projectId == null || !hasTeam) return;
        var id = UiSupport.textField("e.g. ST-104", "Student ID");
        var name = UiSupport.textField("Student name", "Student name");
        var grid = UiSupport.formGrid();
        UiSupport.addFormRow(grid, 0, "Student ID", id);
        UiSupport.addFormRow(grid, 1, "Name", name);
        UiSupport.showFormDialog(getScene().getWindow(), "Add student",
                "Add a student to this project's team", grid, () -> {
                    if (id.getText().isBlank()) throw new IllegalArgumentException("Student ID is required.");
                    if (name.getText().isBlank()) throw new IllegalArgumentException("Student name is required.");
                    return new StudentForm(id.getText().trim(), name.getText().trim());
                }).ifPresent(form -> operations.submit(manager -> {
                    manager.addStudent(projectId, form.id(), form.name());
                    return null;
                }, ignored -> {
                    status.accept("Student added and saved");
                    refresh();
                }, error -> showError("Could not add student", error)));
    }

    private void removeStudent() {
        String projectId = selectedProjectId.get();
        UiSupport.MemberRow member = members.getSelectionModel().getSelectedItem();
        if (projectId == null || member == null) return;
        if (!UiSupport.confirm(getScene().getWindow(), "Remove " + member.name() + "?",
                "A student with assigned tasks cannot be removed until those tasks are reassigned or deleted.")) return;
        operations.submit(manager -> manager.removeStudent(projectId, member.id()), removed -> {
            status.accept(removed ? "Student removed and saved" : "Student was already removed");
            refresh();
        }, error -> showError("Could not remove student", error));
    }

    private void showError(String title, RuntimeException error) {
        status.accept(title);
        UiSupport.showError(getScene() == null ? null : getScene().getWindow(), title, error);
    }

    private record StudentForm(String id, String name) {}
}
