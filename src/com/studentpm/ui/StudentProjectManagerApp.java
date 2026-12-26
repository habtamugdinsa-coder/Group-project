package com.studentpm.ui;

import com.studentpm.services.ProjectCatalog;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class StudentProjectManagerApp extends Application {
    private final ProjectCatalog catalog = new ProjectCatalog();
    private final StatusBar statusBar = new StatusBar();
    private final BorderPane root = new BorderPane();

    @Override
    public void start(Stage stage) {
        AppNav nav = new AppNav();
        ProjectsView projectsView = new ProjectsView(catalog, statusBar);
        TeamsView teamsView = new TeamsView(catalog, statusBar);

        nav.addItem("Projects", projectsView);
        nav.addItem("Teams", teamsView);
        nav.selectFirst();

        Label brand = new Label("Student Project Manager");
        brand.getStyleClass().add("brand");
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        root.setLeft(nav);
        root.setTop(AppHeader.header(brand));
        root.setCenter(nav.getContent());
        root.setBottom(statusBar);

        nav.contentProperty().addListener((observable, oldView, newView) ->
                root.setCenter(newView));

        Scene scene = new Scene(root, 1120, 720);
        scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
        stage.setTitle("Student Project Manager");
        stage.setMinWidth(820);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
