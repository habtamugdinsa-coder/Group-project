package com.studentpm.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

import java.util.EnumMap;
import java.util.Map;

public final class WorkspaceView extends BorderPane {
    private final ProjectTaskQueue operations;
    private final Stage owner;
    private final ObservableList<UiSupport.ProjectChoice> projectChoices =
            FXCollections.observableArrayList();
    private final ComboBox<UiSupport.ProjectChoice> projectPicker = new ComboBox<>(projectChoices);
    private final StringProperty selectedProjectId = new SimpleStringProperty();
    private final StackPane pageHost = new StackPane();
    private final Label status = new Label("Ready");
    private final Map<Section, Button> navigationButtons = new EnumMap<>(Section.class);
    private final Map<Section, RefreshablePage> pages = new EnumMap<>(Section.class);
    private RefreshablePage activePage;

    public WorkspaceView(ProjectTaskQueue operations, Stage owner, String username, Runnable onSignOut) {
        this.operations = operations;
        this.owner = owner;
        getStyleClass().add("workspace");

        setTop(createHeader(username, onSignOut));
        setLeft(createNavigation());
        setCenter(pageHost);
        setBottom(createStatusBar());

        pages.put(Section.OVERVIEW, new DashboardView(operations, this::showProjects, this::setStatus));
        pages.put(Section.PROJECTS, new ProjectsView(
                operations, selectedProjectId, this::refreshProjectChoices, this::selectProject, this::setStatus));
        pages.put(Section.TEAM, new TeamView(operations, selectedProjectId, this::setStatus));
        pages.put(Section.TASKS, new TasksView(operations, selectedProjectId, this::setStatus));
        pages.put(Section.DEADLINES, new DeadlinesView(operations, this::setStatus));
        pages.put(Section.REPORTS, new ReportsView(operations, selectedProjectId, this::setStatus));

        selectedProjectId.addListener((observable, previous, selected) -> {
            if (activePage != null) activePage.refresh();
        });
        sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) installKeyboardShortcuts(newScene);
        });

        show(Section.OVERVIEW);
        refreshProjectChoices(null);
    }

    private Node createHeader(String username, Runnable onSignOut) {
        Label brand = new Label("Student Project Manager");
        brand.getStyleClass().add("brand-title");
        Label scope = new Label("Academic projects, teams, and tasks");
        scope.getStyleClass().add("brand-subtitle");
        VBox branding = new VBox(3, brand, scope);

        Label projectLabel = new Label("Active project");
        projectLabel.getStyleClass().add("picker-label");
        projectLabel.setLabelFor(projectPicker);
        projectPicker.setPromptText("Choose a project");
        projectPicker.setAccessibleText("Choose active project");
        projectPicker.setMaxWidth(330);
        projectPicker.valueProperty().addListener((observable, previous, choice) ->
                selectedProjectId.set(choice == null ? null : choice.id()));

        HBox picker = new HBox(10, projectLabel, projectPicker);
        picker.setAlignment(Pos.CENTER_RIGHT);
        Button signOut = new Button("Sign out (" + username + ")");
        signOut.setOnAction(event -> onSignOut.run());
        HBox header = new HBox(20, branding, picker, signOut);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 28, 18, 28));
        HBox.setHgrow(branding, Priority.ALWAYS);
        header.getStyleClass().add("app-header");
        return header;
    }

    private Node createNavigation() {
        VBox nav = new VBox(7);
        nav.setPadding(new Insets(24, 14, 24, 14));
        nav.setPrefWidth(220);
        nav.getStyleClass().add("sidebar");
        Label sectionTitle = new Label("WORKSPACE");
        sectionTitle.getStyleClass().add("nav-section-title");
        nav.getChildren().add(sectionTitle);
        addNavigation(nav, Section.OVERVIEW, "Overview", "Show project and task summary");
        addNavigation(nav, Section.PROJECTS, "Projects", "Create and manage academic projects");
        addNavigation(nav, Section.TEAM, "Team", "Manage the active project's team");
        addNavigation(nav, Section.TASKS, "Tasks", "Assign and track project tasks");
        addNavigation(nav, Section.DEADLINES, "Deadlines", "Review upcoming and overdue tasks");
        addNavigation(nav, Section.REPORTS, "Reports", "Review project progress and contributions");
        return nav;
    }

    private void addNavigation(VBox nav, Section section, String text, String accessibleText) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAccessibleText(accessibleText);
        button.getStyleClass().add("nav-button");
        button.setOnAction(event -> show(section));
        navigationButtons.put(section, button);
        nav.getChildren().add(button);
    }

    private Node createStatusBar() {
        HBox bar = new HBox(status);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 24, 10, 24));
        bar.getStyleClass().add("status-bar");
        return bar;
    }

    private void show(Section section) {
        activePage = pages.get(section);
        pageHost.getChildren().setAll(activePage.view());
        navigationButtons.forEach((key, button) -> {
            button.getStyleClass().setAll("nav-button");
            if (key == section) button.getStyleClass().add("nav-button-active");
        });
        activePage.refresh();
    }

    private void showProjects() {
        show(Section.PROJECTS);
    }

    private void selectProject(String projectId) {
        UiSupport.ProjectChoice choice = projectChoices.stream()
                .filter(project -> project.id().equals(projectId))
                .findFirst()
                .orElse(null);
        if (choice != null) projectPicker.getSelectionModel().select(choice);
    }

    private void refreshProjectChoices(String preferredProjectId) {
        operations.submit(UiSupport::projectChoices, choices -> {
            String selected = preferredProjectId == null
                    ? selectedProjectId.get() : preferredProjectId;
            projectChoices.setAll(choices);
            UiSupport.ProjectChoice choice = choices.stream()
                    .filter(project -> project.id().equals(selected))
                    .findFirst()
                    .orElse(choices.isEmpty() ? null : choices.get(0));
            projectPicker.getSelectionModel().select(choice);
            if (choice == null) selectedProjectId.set(null);
        }, error -> {
            setStatus("Could not load project list");
            UiSupport.showError(owner, "Could not load projects", error);
        });
    }

    private void installKeyboardShortcuts(Scene scene) {
        Section[] sections = Section.values();
        KeyCode[] keys = {KeyCode.DIGIT1, KeyCode.DIGIT2, KeyCode.DIGIT3,
                KeyCode.DIGIT4, KeyCode.DIGIT5, KeyCode.DIGIT6};
        for (int index = 0; index < sections.length; index++) {
            Section section = sections[index];
            scene.getAccelerators().put(
                    new KeyCodeCombination(keys[index], KeyCombination.SHORTCUT_DOWN),
                    () -> show(section));
        }
    }

    private void setStatus(String message) {
        status.setText(message);
    }

    private enum Section {
        OVERVIEW, PROJECTS, TEAM, TASKS, DEADLINES, REPORTS
    }

    interface RefreshablePage {
        Node view();
        void refresh();
    }
}
