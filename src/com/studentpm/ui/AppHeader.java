package com.studentpm.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

public final class AppHeader {
    private AppHeader() {}

    public static BorderPane header(Label brand) {
        BorderPane header = new BorderPane();
        header.getStyleClass().add("app-header");
        header.setPadding(new Insets(14, 24, 14, 24));
        header.setLeft(brand);
        BorderPane.setAlignment(brand, Pos.CENTER_LEFT);
        return header;
    }
}
