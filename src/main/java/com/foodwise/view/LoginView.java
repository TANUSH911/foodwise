package com.foodwise.view;

import com.foodwise.entity.AppUser;
import com.foodwise.service.AuthService;
import com.foodwise.view.components.Theme;
import com.foodwise.view.components.Ui;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.AccessibleRole;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.FontWeight;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/** Sign-in screen: username, password, and a clear message when they don't match. */
public class LoginView extends StackPane {

    private final AuthService auth;
    private final Consumer<AppUser> onLogin;
    private final TextField username = Ui.textField("e.g. Bhavana");
    private final PasswordField password = new PasswordField();
    private final Label error = Ui.errorLabel();
    private final Button signIn;

    public LoginView(AuthService auth, Consumer<AppUser> onLogin) {
        this.auth = auth;
        this.onLogin = onLogin;
        setBackground(Theme.fill(Theme.BG, 0));

        password.setPromptText("Your password");
        Ui.styleInput(password);
        error.setAccessibleRole(AccessibleRole.TEXT);

        signIn = Ui.primary("Sign in", null, this::submit);
        signIn.setDefaultButton(true); // Enter in either field signs in
        signIn.setMaxWidth(Double.MAX_VALUE);

        VBox card = Ui.card(
                brand(),
                Ui.text("Welcome back", Theme.TEXT_XL, FontWeight.BOLD, Theme.INK),
                Ui.muted("Sign in to see what's in your kitchen and what to eat first."),
                Ui.field("Username", username, null),
                Ui.field("Password", password, error),
                signIn);
        card.setSpacing(16);
        card.setPadding(new Insets(36));
        card.setMaxSize(420, USE_PREF_SIZE);
        card.setBackground(Theme.fill(Theme.SURFACE, Theme.RADIUS_XL));
        card.setBorder(Theme.border(Theme.LINE, Theme.RADIUS_XL, 1));
        VBox.setMargin(signIn, new Insets(6, 0, 0, 0));

        getChildren().add(card);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(24));
        Platform.runLater(username::requestFocus);
    }

    static HBox brand() {
        Label name = Ui.text("FoodWise", Theme.TEXT_L, FontWeight.BOLD, Theme.INK);
        name.setWrapText(false);
        HBox brand = new HBox(10, Ui.avatar(Ui.icon("leaf", 20, Theme.INK), 38, Theme.ACCENT), name);
        brand.setAlignment(Pos.CENTER_LEFT);
        return brand;
    }

    private void submit() {
        if (username.getText().isBlank() || password.getText().isEmpty()) {
            error.setText("Enter your username and password.");
            return;
        }
        error.setText("");
        signIn.setDisable(true);
        signIn.setText("Signing in…");
        String name = username.getText();
        String secret = password.getText();
        // Hashing takes ~0.1 s on purpose; do it off the UI thread so the window stays responsive.
        CompletableFuture.supplyAsync(() -> auth.login(name, secret))
                .whenComplete((user, failure) -> Platform.runLater(() -> finish(user, failure)));
    }

    private void finish(Optional<AppUser> user, Throwable failure) {
        signIn.setDisable(false);
        signIn.setText("Sign in");
        if (failure != null) {
            error.setText("Couldn't check your password: " + failure.getMessage());
        } else if (user.isEmpty()) {
            error.setText("That username and password don't match. Check Caps Lock and try again.");
            password.clear();
            password.requestFocus();
        } else {
            onLogin.accept(user.get());
        }
    }
}
