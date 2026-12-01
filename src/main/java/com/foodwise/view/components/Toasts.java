package com.foodwise.view.components;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.AccessibleRole;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/**
 * Short messages in the top-right corner of the window that fade out on their own.
 * Sits on top of the screen content; clicks pass through the empty space around it.
 */
public class Toasts extends VBox {

    public Toasts() {
        super(10);
        setAlignment(Pos.TOP_RIGHT);
        setPadding(new Insets(84, 20, 20, 20));
        setPickOnBounds(false);
        setMaxWidth(420);
    }

    public void show(String message) {
        add(row(message, Theme.DARK, Theme.ON_DARK, null), Duration.seconds(3.5));
    }

    public void warning(String message) {
        HBox toast = row(message, Theme.softColor(com.foodwise.entity.Urgency.USE_TODAY),
                Theme.textColor(com.foodwise.entity.Urgency.USE_TODAY), "bell");
        add(toast, Duration.seconds(5));
    }

    /** Toast with an Undo button, for one-click actions that change the waste stats. */
    public void undo(String message, Runnable undo) {
        HBox toast = row(message, Theme.DARK, Theme.ON_DARK, null);
        Button undoButton = Ui.link("Undo", () -> {
            undo.run();
            getChildren().remove(toast);
        });
        undoButton.setTextFill(Theme.ACCENT);
        undoButton.setAccessibleText("Undo: " + message);
        toast.getChildren().add(undoButton);
        add(toast, Duration.seconds(8));
    }

    private HBox row(String message, Color background, Color color, String iconName) {
        Label text = Ui.text(message, Theme.TEXT_M - 1, FontWeight.BOLD, color);
        text.setMaxWidth(320);
        HBox toast = new HBox(12);
        if (iconName != null) {
            toast.getChildren().add(Ui.icon(iconName, 18, color));
        }
        toast.getChildren().add(text);
        toast.setAlignment(Pos.CENTER_LEFT);
        toast.setPadding(new Insets(12, 16, 12, 16));
        toast.setBackground(Theme.fill(background, Theme.RADIUS_M));
        toast.setEffect(Theme.shadow());
        toast.setMaxWidth(USE_PREF_SIZE);
        toast.setAccessibleRole(AccessibleRole.TEXT);
        toast.setAccessibleText(message);
        return toast;
    }

    private void add(HBox toast, Duration visibleFor) {
        getChildren().add(0, toast);
        FadeTransition in = new FadeTransition(Duration.millis(150), toast);
        in.setFromValue(0);
        in.setToValue(1);
        in.play();
        PauseTransition wait = new PauseTransition(visibleFor);
        wait.setOnFinished(e -> {
            FadeTransition out = new FadeTransition(Duration.millis(200), toast);
            out.setToValue(0);
            out.setOnFinished(done -> getChildren().remove(toast));
            out.play();
        });
        // Keep the toast while the mouse is on it, so there is time to press Undo.
        toast.hoverProperty().addListener((obs, was, hover) -> {
            if (hover) wait.stop(); else wait.playFromStart();
        });
        wait.play();
    }
}
