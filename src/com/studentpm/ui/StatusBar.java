package com.studentpm.ui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class StatusBar extends HBox {
    private final Label message = new Label("Ready");

    public StatusBar() {
        getStyleClass().add("status-bar");
        setPadding(new Insets(8, 24, 8, 24));
        message.getStyleClass().add("status-message");
        getChildren().add(message);
    }

    public void show(String text, StatusType type) {
        Platform.runLater(() -> {
            message.setText(text);
            message.getStyleClass().removeAll("status-success", "status-error", "status-info");
            message.getStyleClass().add(type.cssClass);
        });
    }

    public enum StatusType {
        INFO("status-info"), SUCCESS("status-success"), ERROR("status-error");
        private final String cssClass;
        StatusType(String cssClass) { this.cssClass = cssClass; }
    }
}
