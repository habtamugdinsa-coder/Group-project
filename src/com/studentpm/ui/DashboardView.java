package com.studentpm.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

final class DashboardView extends VBox implements WorkspaceView.RefreshablePage {
    private final ProjectTaskQueue operations;
    private final Runnable openProjects;
    private final Consumer<String> status;
    private final GridPane summary = new GridPane();
    private final TableView<UiSupport.DeadlineRow> upcoming =
            UiSupport.table("Tasks due within the upcoming window");

    DashboardView(ProjectTaskQueue operations, Runnable openProjects, Consumer<String> status) {
        this.operations = operations;
        this.openProjects = openProjects;
        this.status = status;
        getStyleClass().add("page");

        Label heading = new Label("Overview");
        heading.getStyleClass().add("page-title");
        Label subtitle = new Label("A clear view of your projects and the work that needs attention.");
        subtitle.getStyleClass().add("page-subtitle");
        Button projects = new Button("Manage projects");
        projects.getStyleClass().add("primary-button");
        projects.setAccessibleText("Open project management");
        projects.setOnAction(event -> openProjects.run());
        HBox titleRow = new HBox(20, new VBox(4, heading, subtitle), projects);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(titleRow.getChildren().get(0), Priority.ALWAYS);

        summary.setHgap(14);
        summary.setVgap(14);
        summary.getStyleClass().add("summary-grid");
        for (int index = 0; index < 4; index++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(25);
            column.setHgrow(Priority.ALWAYS);
            summary.getColumnConstraints().add(column);
        }
        TableColumn<UiSupport.DeadlineRow, String> project =
                UiSupport.column("Project", UiSupport.DeadlineRow::projectTitle, 180);
        TableColumn<UiSupport.DeadlineRow, String> task =
                UiSupport.column("Task", UiSupport.DeadlineRow::title, 220);
        TableColumn<UiSupport.DeadlineRow, String> assignee =
                UiSupport.column("Assignee", UiSupport.DeadlineRow::assignee, 150);
        TableColumn<UiSupport.DeadlineRow, String> due =
                UiSupport.column("Due date", row -> UiSupport.date(row.deadline()), 120);
        upcoming.getColumns().addAll(project, task, assignee, due);

        Label upcomingTitle = new Label("Coming up");
        upcomingTitle.getStyleClass().add("section-title");
        VBox tableCard = new VBox(12, upcomingTitle, upcoming);
        tableCard.getStyleClass().add("content-card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        getChildren().addAll(titleRow, summary, tableCard);
    }

    @Override
    public VBox view() {
        return this;
    }

    @Override
    public void refresh() {
        status.accept("Loading overview...");
        operations.submit(UiSupport::dashboardSnapshot, data -> {
            summary.getChildren().clear();
            addMetric(0, "Projects", data.projectCount(), "Across your workspace");
            addMetric(1, "Tasks", data.taskCount(), data.completedTaskCount() + " completed");
            addMetric(2, "Upcoming", data.upcomingCount(), "Due today through 7 days ahead");
            addMetric(3, "Overdue", data.overdueCount(), "Open tasks past their deadline");
            upcoming.getItems().setAll(data.upcoming());
            upcoming.setPlaceholder(UiSupport.emptyState(
                    "No upcoming tasks", "Tasks due in the next seven days will appear here."));
            status.accept("Overview updated");
        }, error -> {
            status.accept("Could not load overview");
            UiSupport.showError(getScene() == null ? null : getScene().getWindow(),
                    "Could not load overview", error);
        });
    }

    private void addMetric(int column, String label, int value, String detail) {
        Label number = new Label(Integer.toString(value));
        number.getStyleClass().add("metric-value");
        Label title = new Label(label);
        title.getStyleClass().add("metric-label");
        Label supporting = new Label(detail);
        supporting.getStyleClass().add("metric-detail");
        VBox card = new VBox(7, title, number, supporting);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("metric-card");
        GridPane.setHgrow(card, Priority.ALWAYS);
        summary.add(card, column, 0);
    }
}
