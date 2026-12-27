package com.studentpm.ui;

import javafx.beans.property.StringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

final class ReportsView extends VBox implements WorkspaceView.RefreshablePage {
    private final ProjectTaskQueue operations;
    private final StringProperty selectedProjectId;
    private final Consumer<String> status;
    private final Label progressValue = new Label("Not available yet");
    private final Label taskCount = new Label("0 tasks");
    private final ProgressBar progressBar = new ProgressBar(0);
    private final GridPane metrics = new GridPane();
    private final TableView<UiSupport.ContributionRow> contributions =
            UiSupport.table("Individual project contributions");
    private final VBox reportContent = new VBox(16);

    ReportsView(ProjectTaskQueue operations, StringProperty selectedProjectId, Consumer<String> status) {
        this.operations = operations;
        this.selectedProjectId = selectedProjectId;
        this.status = status;
        getStyleClass().add("page");

        Label heading = new Label("Reports");
        heading.getStyleClass().add("page-title");
        Label subtitle = new Label("Project completion and each student's weighted share of completed work.");
        subtitle.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, heading, subtitle);
        header.getStyleClass().add("page-header");

        progressValue.getStyleClass().add("metric-value");
        taskCount.getStyleClass().add("metric-detail");
        progressBar.setMaxWidth(Double.MAX_VALUE);
        VBox progressCard = new VBox(10, new Label("Project completion"), progressValue, progressBar, taskCount);
        progressCard.getStyleClass().add("metric-card");
        metrics.setHgap(14);
        metrics.setVgap(14);
        metrics.add(progressCard, 0, 0);
        GridPane.setHgrow(progressCard, Priority.ALWAYS);

        TableColumn<UiSupport.ContributionRow, String> student =
                UiSupport.column("Student", UiSupport.ContributionRow::studentName, 190);
        TableColumn<UiSupport.ContributionRow, String> id =
                UiSupport.column("Student ID", UiSupport.ContributionRow::studentId, 140);
        TableColumn<UiSupport.ContributionRow, String> assigned =
                UiSupport.column("Assigned", row -> Integer.toString(row.assigned()), 100);
        TableColumn<UiSupport.ContributionRow, String> completed =
                UiSupport.column("Completed", row -> Integer.toString(row.completed()), 110);
        TableColumn<UiSupport.ContributionRow, String> share =
                UiSupport.column("Weighted contribution", UiSupport.ContributionRow::contribution, 190);
        contributions.getColumns().addAll(student, id, assigned, completed, share);
        VBox contributionCard = new VBox(12, new Label("Individual contributions"), contributions);
        contributionCard.getStyleClass().add("content-card");
        VBox.setVgrow(contributions, Priority.ALWAYS);
        VBox.setVgrow(contributionCard, Priority.ALWAYS);
        reportContent.getChildren().addAll(metrics, contributionCard);
        VBox.setVgrow(reportContent, Priority.ALWAYS);
        getChildren().addAll(header, reportContent);
    }

    @Override
    public VBox view() {
        return this;
    }

    @Override
    public void refresh() {
        String projectId = selectedProjectId.get();
        if (projectId == null) {
            progressValue.setText("Select a project");
            taskCount.setText("No active project");
            progressBar.setProgress(0);
            contributions.getItems().clear();
            contributions.setPlaceholder(UiSupport.emptyState(
                    "Choose a project", "Select a project above to view its reports."));
            status.accept("Select a project to view reports");
            return;
        }
        progressValue.setText("Loading...");
        taskCount.setText("Refreshing report data");
        progressBar.setProgress(0);
        contributions.getItems().clear();
        status.accept("Calculating reports...");
        operations.submit(manager -> UiSupport.reportSnapshot(manager, projectId), report -> {
            String completion = UiSupport.percent(report.completion());
            progressValue.setText(completion);
            taskCount.setText(report.completed() + " completed · " + report.inProgress()
                    + " in progress · " + report.notStarted() + " not started of "
                    + report.totalTasks() + " task(s)");
            progressBar.setProgress(report.completion().isPresent()
                    ? report.completion().getAsDouble() / 100.0 : 0);
            progressBar.setAccessibleText("Project completion: " + completion);
            contributions.getItems().setAll(report.contributions());
            contributions.setPlaceholder(UiSupport.emptyState(
                    "No team members", "Add students to this project's team to report contributions."));
            status.accept("Reports updated");
        }, error -> {
            status.accept("Could not calculate reports");
            UiSupport.showError(getScene() == null ? null : getScene().getWindow(),
                    "Could not calculate reports", error);
        });
    }
}
