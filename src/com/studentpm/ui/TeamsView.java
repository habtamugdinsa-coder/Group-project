package com.studentpm.ui;

import com.studentpm.model.Project;
import com.studentpm.model.Team;
import com.studentpm.services.ProjectCatalog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.LinkedHashMap;
import java.util.Map;

public class TeamsView extends BorderPane {
    private final ProjectCatalog catalog;
    private final StatusBar statusBar;
    private final VBox teams = new VBox(10);

    public TeamsView(ProjectCatalog catalog, StatusBar statusBar) {
        this.catalog = catalog;
        this.statusBar = statusBar;
        getStyleClass().add("view");
        setPadding(new Insets(24));

        Label heading = new Label("Teams");
        heading.getStyleClass().add("page-title");
        Label subtitle = new Label("Review teams and members assigned to projects.");
        subtitle.getStyleClass().add("page-subtitle");

        Button refresh = new Button("Refresh");
        refresh.getStyleClass().addAll("button", "secondary");
        refresh.setOnAction(event -> render());
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox title = new VBox(4, heading, subtitle);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(title, spacer, refresh);

        ScrollPane scroll = new ScrollPane(teams);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("teams-scroll");
        VBox content = new VBox(18, header, scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        setCenter(content);
        render();
    }

    private void render() {
        teams.getChildren().clear();
        Map<String, Team> uniqueTeams = new LinkedHashMap<>();
        for (Project project : catalog.listAll()) {
            if (project.getTeam() != null) {
                uniqueTeams.putIfAbsent(project.getTeam().getName(), project.getTeam());
            }
        }

        if (uniqueTeams.isEmpty()) {
            VBox empty = new VBox(8);
            empty.setAlignment(Pos.CENTER);
            empty.setPadding(new Insets(60));
            Label icon = new Label("0");
            icon.getStyleClass().add("empty-icon");
            Label title = new Label("No teams assigned");
            title.getStyleClass().add("empty-title");
            Label copy = new Label("Assign a team when creating or editing a project.");
            copy.getStyleClass().add("empty-copy");
            empty.getChildren().addAll(icon, title, copy);
            teams.getChildren().add(empty);
            statusBar.show("No teams assigned.", StatusBar.StatusType.INFO);
            return;
        }

        for (Team team : uniqueTeams.values()) {
            HBox card = new HBox(16);
            card.getStyleClass().add("team-card");
            card.setAlignment(Pos.CENTER_LEFT);
            Label initial = new Label(teamInitial(team.getName()));
            initial.getStyleClass().add("team-avatar");
            VBox identity = new VBox(3);
            Label name = new Label(team.getName());
            name.getStyleClass().add("team-name");
            Label count = new Label(team.getMembers().size()
                    + (team.getMembers().size() == 1 ? " member" : " members"));
            count.getStyleClass().add("team-count");
            identity.getChildren().addAll(name, count);
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            VBox members = new VBox(2);
            for (String member : team.getMembers()) {
                Label memberLabel = new Label(member);
                memberLabel.getStyleClass().add("member-label");
                members.getChildren().add(memberLabel);
            }
            if (team.getMembers().isEmpty()) {
                Label none = new Label("No members");
                none.getStyleClass().add("empty-copy");
                members.getChildren().add(none);
            }
            card.getChildren().addAll(initial, identity, spacer, members);
            teams.getChildren().add(card);
        }
        statusBar.show(uniqueTeams.size() + " team(s) loaded.", StatusBar.StatusType.INFO);
    }

    private String teamInitial(String name) {
        if (name == null || name.isBlank()) return "?";
        return name.trim().substring(0, 1).toUpperCase();
    }
}
