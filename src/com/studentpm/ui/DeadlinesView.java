package com.studentpm.ui;

import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

final class DeadlinesView extends VBox implements WorkspaceView.RefreshablePage {
    private final ProjectTaskQueue operations;
    private final Consumer<String> status;
    private final TableView<UiSupport.DeadlineRow> upcoming =
            UiSupport.table("Upcoming project tasks");
    private final TableView<UiSupport.DeadlineRow> overdue =
            UiSupport.table("Overdue project tasks");

    DeadlinesView(ProjectTaskQueue operations, Consumer<String> status) {
        this.operations = operations;
        this.status = status;
        getStyleClass().add("page");

        configureColumns(upcoming);
        configureColumns(overdue);
        Tab upcomingTab = new Tab("Upcoming", upcoming);
        Tab overdueTab = new Tab("Overdue", overdue);
        upcomingTab.setClosable(false);
        overdueTab.setClosable(false);
        TabPane tabs = new TabPane(upcomingTab, overdueTab);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setAccessibleText("Upcoming and overdue task lists");
        VBox.setVgrow(tabs, Priority.ALWAYS);

        Label heading = new Label("Deadlines");
        heading.getStyleClass().add("page-title");
        Label subtitle = new Label("Upcoming includes today through seven days ahead. Completed tasks are excluded.");
        subtitle.getStyleClass().add("page-subtitle");
        subtitle.setWrapText(true);
        VBox header = new VBox(4, heading, subtitle);
        header.getStyleClass().add("page-header");
        VBox card = new VBox(tabs);
        card.getStyleClass().add("content-card");
        VBox.setVgrow(card, Priority.ALWAYS);
        getChildren().addAll(header, card);
    }

    @Override
    public VBox view() {
        return this;
    }

    @Override
    public void refresh() {
        status.accept("Checking deadlines...");
        operations.submit(UiSupport::deadlineSnapshot, snapshot -> {
            upcoming.getItems().setAll(snapshot.upcoming());
            overdue.getItems().setAll(snapshot.overdue());
            upcoming.setPlaceholder(UiSupport.emptyState(
                    "Nothing due soon", "Tasks due today through the next seven days will appear here."));
            overdue.setPlaceholder(UiSupport.emptyState(
                    "No overdue tasks", "Open tasks past their deadline will appear here."));
            status.accept(snapshot.upcoming().size() + " upcoming · "
                    + snapshot.overdue().size() + " overdue");
        }, error -> {
            status.accept("Could not load deadlines");
            UiSupport.showError(getScene() == null ? null : getScene().getWindow(),
                    "Could not load deadlines", error);
        });
    }

    private static void configureColumns(TableView<UiSupport.DeadlineRow> table) {
        TableColumn<UiSupport.DeadlineRow, String> project =
                UiSupport.column("Project", UiSupport.DeadlineRow::projectTitle, 175);
        TableColumn<UiSupport.DeadlineRow, String> task =
                UiSupport.column("Task", UiSupport.DeadlineRow::title, 200);
        TableColumn<UiSupport.DeadlineRow, String> assignee =
                UiSupport.column("Assignee", UiSupport.DeadlineRow::assignee, 150);
        TableColumn<UiSupport.DeadlineRow, String> due =
                UiSupport.column("Due date", row -> UiSupport.date(row.deadline()), 125);
        TableColumn<UiSupport.DeadlineRow, String> state =
                UiSupport.column("Status", row -> row.status().getLabel(), 125);
        table.getColumns().setAll(List.of(project, task, assignee, due, state));
    }
}
