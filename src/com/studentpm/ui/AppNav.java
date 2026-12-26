package com.studentpm.ui;

import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;

public class AppNav extends VBox {
    private final ToggleGroup group = new ToggleGroup();
    private final Map<String, Node> items = new LinkedHashMap<>();
    private final SimpleObjectProperty<Node> content = new SimpleObjectProperty<>();

    public AppNav() {
        getStyleClass().add("nav");
        setPadding(new Insets(16, 10, 16, 10));
        setSpacing(6);
        setPrefWidth(190);
        setMinWidth(150);
    }

    public void addItem(String label, Node node) {
        items.put(label, node);
        ToggleButton button = new ToggleButton(label);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setToggleGroup(group);
        button.getStyleClass().add("nav-item");
        button.setOnAction(event -> content.set(node));
        VBox.setVgrow(button, Priority.NEVER);
        getChildren().add(button);
    }

    public void selectFirst() {
        if (!getChildren().isEmpty()) {
            ToggleButton first = (ToggleButton) getChildren().get(0);
            first.setSelected(true);
            content.set(items.values().iterator().next());
        }
    }

    public ReadOnlyObjectProperty<Node> contentProperty() {
        return content;
    }

    public Node getContent() {
        return content.get();
    }
}
