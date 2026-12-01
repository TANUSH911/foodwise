package com.foodwise.view;

import com.foodwise.view.components.Ui;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Base class of the four main screens (Home, Pantry, Recipes, Stats).
 * Gives them the same page width and spacing and a shared header layout;
 * each subclass decides what {@link #refresh()} draws.
 */
public abstract class Screen extends VBox implements Refreshable {

    /** The window around the screen: navigation, toasts and the shared item/recipe actions. */
    protected final MainLayout shell;

    protected Screen(MainLayout shell) {
        super(24);
        this.shell = shell;
        setPadding(new Insets(8, 32, 48, 32));
        setMaxWidth(1180);
    }

    /** Big page title with an optional line under it and buttons on the right. */
    protected static HBox pageHeader(Node titleBlock, Node... actions) {
        HBox head = new HBox(16, titleBlock, Ui.spacer());
        head.getChildren().addAll(actions);
        head.setAlignment(Pos.BOTTOM_LEFT);
        return head;
    }

    protected static VBox titleBlock(String title, Label subtitle) {
        VBox block = new VBox(4, Ui.title(title));
        if (subtitle != null) {
            block.getChildren().add(subtitle);
        }
        HBox.setHgrow(block, Priority.SOMETIMES);
        return block;
    }

    /** Section title on the left, e.g. a "See all" link on the right. */
    protected static HBox sectionHeader(Node... left) {
        HBox head = new HBox(10, left);
        head.setAlignment(Pos.CENTER_LEFT);
        return head;
    }
}
