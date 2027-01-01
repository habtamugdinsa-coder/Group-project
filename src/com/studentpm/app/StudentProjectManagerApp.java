package com.studentpm.app;

import com.studentpm.services.AccountStore;
import com.studentpm.ui.ProjectTaskQueue;
import com.studentpm.ui.SignInView;
import com.studentpm.ui.WorkspaceView;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public final class StudentProjectManagerApp extends Application {
    private ProjectTaskQueue operations;

    @Override
    public void start(Stage stage) {
        operations = new ProjectTaskQueue();
        BorderPane root = new BorderPane();
        Scene scene = new Scene(root, 1240, 820);
        var stylesheet = StudentProjectManagerApp.class.getResource("/styles/app.css");
        if (stylesheet == null) throw new IllegalStateException("The desktop stylesheet could not be loaded.");
        scene.getStylesheets().add(stylesheet.toExternalForm());

        stage.setTitle("Student Project Manager");
        stage.setMinWidth(940);
        stage.setMinHeight(640);
        stage.setScene(scene);
        root.setCenter(loadingView());
        stage.show();

        operations.initialize(
                () -> showSignIn(root, stage),
                error -> showStartupError(root, stage, error));
    }

    private void showSignIn(BorderPane root, Stage stage) {
        root.setCenter(new SignInView(new AccountStore(), username -> root.setCenter(
                new WorkspaceView(operations, stage, username, () -> showSignIn(root, stage)))));
    }

    @Override
    public void stop() {
        if (operations != null) operations.close();
    }

    private VBox loadingView() {
        Label title = new Label("Loading your projects");
        title.getStyleClass().add("loading-title");
        Label detail = new Label("Reading the local project file...");
        detail.getStyleClass().add("muted-text");
        VBox view = new VBox(10, title, detail);
        view.setAlignment(Pos.CENTER);
        view.getStyleClass().add("startup-state");
        return view;
    }

    private void showStartupError(BorderPane root, Stage stage, RuntimeException error) {
        Label title = new Label("Could not load saved projects");
        title.getStyleClass().add("page-title");
        Label detail = new Label(error.getMessage() == null
                ? "Check the project data file and try again."
                : error.getMessage());
        detail.setWrapText(true);
        detail.getStyleClass().add("error-text");
        Button retry = new Button("Try again");
        retry.getStyleClass().add("primary-button");
        retry.setOnAction(event -> {
            root.setCenter(loadingView());
            operations.initialize(
                    () -> showSignIn(root, stage),
                    nextError -> showStartupError(root, stage, nextError));
        });
        VBox view = new VBox(14, title, detail, retry);
        view.setAlignment(Pos.CENTER);
        view.getStyleClass().add("startup-state");
        root.setCenter(view);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
