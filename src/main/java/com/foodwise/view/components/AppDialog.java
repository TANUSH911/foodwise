package com.foodwise.view.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * A modal window with a scrolling body and a button row at the bottom.
 * Escape closes it. Subclasses (e.g. {@link ItemFormDialog}) fill the body; simple
 * messages use it directly.
 */
public class AppDialog extends Stage {

    private final VBox body = new VBox(14);
    private final HBox footer = new HBox(10);
    private final BorderPane root;

    public AppDialog(Window owner, String title, double width) {
        this(owner, title, width, true);
    }

    /** {@code showHeading = false} leaves the title out of the body, for dialogs that draw their own header. */
    protected AppDialog(Window owner, String title, double width, boolean showHeading) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle(title);

        body.setPadding(new Insets(24));
        if (showHeading) {
            body.getChildren().add(Ui.text(title, Theme.TEXT_XL, FontWeight.BOLD, Theme.INK));
        }
        ScrollPane scroll = Ui.scroll(body, Theme.SURFACE);

        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(14, 24, 14, 24));
        footer.setBackground(Theme.fill(Theme.BG, 0));

        root = new BorderPane(scroll);
        root.setBottom(footer);
        root.setPrefWidth(width);
        root.setBackground(Theme.fill(Theme.SURFACE, 0));

        Scene scene = new Scene(root);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                close();
            }
        });
        setScene(scene);
        setOnShowing(e -> fitToContent());
    }

    /**
     * Sizes the window to its content, but never taller than 85% of the screen (the body scrolls instead).
     * Called again when the content grows, e.g. when error messages appear.
     */
    protected void fitToContent() {
        root.setPrefHeight(Region.USE_COMPUTED_SIZE);
        root.applyCss();
        root.layout();
        double max = Screen.getPrimary().getVisualBounds().getHeight() * 0.85;
        root.setPrefHeight(Math.min(root.prefHeight(root.getPrefWidth()), max));
        if (isShowing()) {
            sizeToScene();
        }
    }

    /** Adds content to the scrolling body. */
    public void addContent(Node... nodes) {
        body.getChildren().addAll(nodes);
    }

    /** Adds buttons to the bottom row, left to right. Put the main action last. */
    public void addButtons(Node... buttons) {
        footer.getChildren().addAll(buttons);
    }

    protected VBox body() {
        return body;
    }
}
