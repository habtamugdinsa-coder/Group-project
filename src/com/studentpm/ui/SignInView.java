package com.studentpm.ui;

import com.studentpm.services.AccountStore;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/** Home page shown before the workspace: sign in or create an account. */
public final class SignInView extends VBox {
    public SignInView(AccountStore accounts, Consumer<String> onSignedIn) {
        super(10);
        setAlignment(Pos.CENTER);
        getStyleClass().add("startup-state");

        Label title = new Label("Student Project Manager");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Sign in to continue, or enter new details and create an account.");
        subtitle.getStyleClass().add("muted-text");
        TextField username = new TextField();
        username.setPromptText("Username");
        username.setMaxWidth(300);
        PasswordField password = new PasswordField();
        password.setPromptText("Password (at least 6 characters)");
        password.setMaxWidth(300);
        Label message = new Label();
        message.getStyleClass().add("error-text");

        Button signIn = new Button("Sign in");
        signIn.getStyleClass().add("primary-button");
        signIn.setDefaultButton(true);
        signIn.setMaxWidth(300);
        signIn.setOnAction(event -> {
            try {
                if (accounts.signIn(username.getText(), password.getText())) {
                    onSignedIn.accept(username.getText().trim());
                } else {
                    message.setText("Wrong username or password.");
                }
            } catch (RuntimeException error) {
                message.setText(error.getMessage());
            }
        });

        Button create = new Button("Create account");
        create.setMaxWidth(300);
        create.setOnAction(event -> {
            try {
                accounts.createAccount(username.getText(), password.getText());
                onSignedIn.accept(username.getText().trim());
            } catch (RuntimeException error) {
                message.setText(error.getMessage());
            }
        });

        getChildren().addAll(title, subtitle, username, password, signIn, create, message);
    }
}
