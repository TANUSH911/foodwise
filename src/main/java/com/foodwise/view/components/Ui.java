package com.foodwise.view.components;

import com.foodwise.entity.FoodCategory;
import com.foodwise.entity.Urgency;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.AccessibleRole;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.Control;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.FontWeight;

/** Small UI building blocks shared by all screens, styled from {@link Theme}. */
public final class Ui {

    private Ui() {
    }

    // ---------- icons ----------

    public static Node icon(String name) {
        return Icons.get(name, 20, Theme.INK);
    }

    public static Node icon(String name, double size, Color color) {
        return Icons.get(name, size, color);
    }

    public static Node categoryIcon(FoodCategory category, double size, Color color) {
        return Icons.get(switch (category) {
            case DAIRY -> "milk";
            case VEGETABLES -> "carrot";
            case FRUITS -> "apple";
            case MEAT -> "beef";
            case BAKERY -> "croissant";
            case GRAINS -> "wheat";
            case FROZEN -> "snowflake";
            case OTHER -> "package";
        }, size, color);
    }

    // ---------- text ----------

    public static Label text(String text, double size, FontWeight weight, Color color) {
        Label label = new Label(text);
        label.setFont(Theme.font(weight, size));
        label.setTextFill(color);
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE); // wrap instead of cutting off with "..."
        return label;
    }

    public static Label title(String text) {
        Label label = text(text, Theme.TEXT_XXL, FontWeight.BOLD, Theme.INK);
        label.setAccessibleRole(AccessibleRole.TEXT);
        return label;
    }

    public static Label heading(String text) {
        return text(text, Theme.TEXT_L, FontWeight.BOLD, Theme.INK);
    }

    public static Label body(String text) {
        return text(text, Theme.TEXT_M - 1, FontWeight.NORMAL, Theme.INK);
    }

    public static Label muted(String text) {
        return text(text, Theme.TEXT_S, FontWeight.NORMAL, Theme.INK_2);
    }

    // ---------- badges and containers ----------

    /** Coloured pill with the urgency word, so urgency is never shown by colour alone. */
    public static Label urgencyBadge(Urgency urgency) {
        Label badge = pill(urgency.getLabel(), Theme.softColor(urgency), Theme.textColor(urgency));
        badge.setAccessibleText("Urgency: " + urgency.getLabel());
        return badge;
    }

    public static Label pill(String text, Color background, Color color) {
        Label pill = new Label(text);
        pill.setFont(Theme.font(FontWeight.BOLD, Theme.TEXT_XS));
        pill.setTextFill(color);
        pill.setBackground(Theme.fill(background, Theme.PILL));
        pill.setPadding(new Insets(4, 10, 4, 10));
        pill.setMinWidth(Region.USE_PREF_SIZE);
        return pill;
    }

    /** White rounded card. */
    public static VBox card(Node... children) {
        VBox card = new VBox(12, children);
        card.setPadding(new Insets(20));
        card.setBackground(Theme.fill(Theme.SURFACE, Theme.RADIUS_L));
        card.setBorder(Theme.border(Theme.LINE, Theme.RADIUS_L, 1));
        card.setEffect(Theme.shadow());
        return card;
    }

    /** Round tinted circle holding an icon, e.g. the food category. */
    public static StackPane avatar(Node icon, double size, Color background) {
        StackPane avatar = new StackPane(new Circle(size / 2, background), icon);
        avatar.setMinSize(size, size);
        avatar.setMaxSize(size, size);
        return avatar;
    }

    /** Card with an icon, a big number and a label. */
    public static VBox statCard(String iconName, String value, String label) {
        StackPane iconBox = avatar(icon(iconName, 20, Theme.ACCENT_TEXT), 40, Theme.ACCENT_SOFT);
        Label number = text(value, Theme.TEXT_XL, FontWeight.BOLD, Theme.INK);
        VBox card = card(iconBox, number, muted(label));
        card.setSpacing(8);
        card.setPadding(new Insets(16));
        card.setAccessibleText(label + ": " + value);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    public static VBox emptyState(String iconName, String title, String text) {
        VBox empty = card(avatar(icon(iconName, 26, Theme.INK_2), 56, Theme.SURFACE_2),
                text(title, Theme.TEXT_M, FontWeight.BOLD, Theme.INK), muted(text));
        empty.setAlignment(Pos.CENTER);
        empty.setPadding(new Insets(36, 20, 36, 20));
        for (Node child : empty.getChildren()) {
            if (child instanceof Label label) {
                label.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
            }
        }
        return empty;
    }

    /** Fills the free space in an HBox. */
    public static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    /** A grid whose columns re-flow with the window: as many as fit at {@code minTileWidth} each. */
    public static TilePane grid(double minTileWidth) {
        TilePane grid = new TilePane(16, 16);
        grid.setTileAlignment(Pos.TOP_LEFT);
        grid.setPrefTileWidth(minTileWidth);
        grid.widthProperty().addListener((obs, old, width) -> {
            double gap = grid.getHgap();
            int columns = Math.max(1, (int) ((width.doubleValue() + gap) / (minTileWidth + gap)));
            grid.setPrefTileWidth(Math.floor((width.doubleValue() - gap * (columns - 1)) / columns));
        });
        return grid;
    }

    /** Vertical scroller with no frame; the content always fills at least the visible height. */
    public static ScrollPane scroll(Region content, Color background) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setBackground(Theme.fill(background, 0));
        scroll.setBorder(null);
        scroll.setPadding(Insets.EMPTY);
        scroll.setFocusTraversable(false);
        content.setBackground(Theme.fill(background, 0));
        content.minHeightProperty().bind(Bindings.createDoubleBinding(
                () -> scroll.getViewportBounds().getHeight(), scroll.viewportBoundsProperty()));
        return scroll;
    }

    // ---------- buttons ----------

    /** Filled accent button for the main action of a screen or dialog. */
    public static Button primary(String text, String iconName, Runnable action) {
        Button button = button(text, iconName, Theme.INK, action);
        paint(button, Theme.ACCENT, Color.web("#ee8448"), Theme.INK, null, Theme.PILL);
        return button;
    }

    /** Outlined white button for secondary actions. */
    public static Button secondary(String text, String iconName, Runnable action) {
        Button button = button(text, iconName, Theme.INK, action);
        paint(button, Theme.SURFACE, Theme.BG, Theme.INK, Theme.LINE, Theme.PILL);
        return button;
    }

    /** Text-only button, e.g. "Cancel" or the Eaten / Wasted card actions. */
    public static Button ghost(String text, String iconName, Runnable action) {
        Button button = button(text, iconName, Theme.INK, action);
        paint(button, Color.TRANSPARENT, Theme.SURFACE_2, Theme.INK, null, Theme.PILL);
        return button;
    }

    /** Red button for destructive actions. */
    public static Button danger(String text, Runnable action) {
        Button button = button(text, null, Color.WHITE, action);
        paint(button, Theme.DANGER, Theme.DANGER_TEXT, Color.WHITE, null, Theme.PILL);
        return button;
    }

    /** Accent text link such as "See pantry". */
    public static Button link(String text, Runnable action) {
        Button link = button(text, null, Theme.ACCENT_TEXT, action);
        paint(link, Color.TRANSPARENT, Color.TRANSPARENT, Theme.ACCENT_TEXT, null, Theme.RADIUS_S);
        link.setPadding(new Insets(0, 6, 0, 6));
        link.hoverProperty().addListener((obs, was, hover) -> link.setUnderline(hover));
        return link;
    }

    /** Square icon-only button. {@code label} is read by screen readers and shown as a tooltip. */
    public static Button iconButton(String iconName, String label, Runnable action) {
        Button button = new Button();
        button.setGraphic(icon(iconName, 18, Theme.INK));
        button.setOnAction(e -> action.run());
        button.setAccessibleText(label);
        button.setTooltip(new javafx.scene.control.Tooltip(label));
        paint(button, Color.TRANSPARENT, Theme.SURFACE_2, Theme.INK, null, Theme.PILL);
        button.setPadding(Insets.EMPTY);
        button.setMinSize(Theme.TOUCH, Theme.TOUCH);
        button.setPrefSize(Theme.TOUCH, Theme.TOUCH);
        return button;
    }

    private static Button button(String text, String iconName, Color iconColor, Runnable action) {
        Button button = new Button(text);
        if (iconName != null) {
            button.setGraphic(icon(iconName, 18, iconColor));
            button.setGraphicTextGap(8);
        }
        button.setOnAction(e -> action.run());
        button.setFont(Theme.font(FontWeight.BOLD, Theme.TEXT_M - 1));
        button.setPadding(new Insets(0, 18, 0, 18));
        button.setMinWidth(Region.USE_PREF_SIZE);
        return button;
    }

    /**
     * Gives a button its colours and keeps them in step with hover, press and keyboard focus.
     * The keyboard focus ring is a 2px dark outline, so it is visible on every background.
     */
    public static void paint(ButtonBase button, Color normal, Color hover, Color text, Color outline, double radius) {
        button.setTextFill(text);
        button.setCursor(Cursor.HAND);
        button.setMinHeight(Theme.TOUCH);
        Runnable update = () -> {
            Color fill = button.isPressed() || button.isHover() ? hover : normal;
            button.setBackground(Theme.fill(fill, radius));
            Color ring = button.isFocusVisible() ? Theme.INK : outline == null ? Color.TRANSPARENT : outline;
            button.setBorder(Theme.border(ring, radius, 2));
        };
        button.hoverProperty().addListener(o -> update.run());
        button.pressedProperty().addListener(o -> update.run());
        button.focusVisibleProperty().addListener(o -> update.run());
        update.run();
    }

    /**
     * Filter chip: a toggle with an optional icon and count. Selected chips are dark,
     * which is also announced to screen readers through the toggle's selected state.
     */
    public static ToggleButton chip(Node icon, String text, Long count, boolean selected, Runnable onSelect) {
        Label label = text(text, Theme.TEXT_S, FontWeight.BOLD, Theme.INK);
        label.setWrapText(false);
        HBox content = new HBox(6);
        content.setAlignment(Pos.CENTER_LEFT);
        if (icon != null) content.getChildren().add(icon);
        content.getChildren().add(label);
        Label countLabel = null;
        if (count != null) {
            countLabel = text(String.valueOf(count), Theme.TEXT_XS, FontWeight.BOLD, Theme.INK_2);
            countLabel.setWrapText(false);
            content.getChildren().add(countLabel);
        }
        ToggleButton chip = new ToggleButton();
        chip.setGraphic(content);
        chip.setSelected(selected);
        chip.setAccessibleText(text + (count == null ? "" : ", " + count));
        chip.setPadding(new Insets(0, 14, 0, 14));
        chip.setMinWidth(Region.USE_PREF_SIZE);
        Label counter = countLabel;
        Color fill = selected ? Theme.DARK : Theme.SURFACE;
        Color hover = selected ? Theme.DARK : Theme.BG;
        paint(chip, fill, hover, selected ? Theme.ON_DARK : Theme.INK, selected ? Theme.DARK : Theme.LINE, Theme.PILL);
        label.setTextFill(selected ? Theme.ON_DARK : Theme.INK);
        if (counter != null) counter.setTextFill(selected ? Theme.ON_DARK_2 : Theme.INK_2);
        chip.setOnAction(e -> onSelect.run());
        return chip;
    }

    // ---------- inputs ----------

    /** Rounded input with a visible label above it and an error line below it. */
    public static TextField textField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        styleInput(field);
        return field;
    }

    /** Search field with a magnifier icon inside it on the left. */
    public static StackPane searchBox(TextField field, String accessibleName) {
        field.setPadding(new Insets(0, 14, 0, 42));
        field.setAccessibleText(accessibleName);
        Node magnifier = icon("search", 18, Theme.INK_2);
        StackPane box = new StackPane(field, magnifier);
        StackPane.setAlignment(magnifier, Pos.CENTER_LEFT);
        StackPane.setMargin(magnifier, new Insets(0, 0, 0, 14));
        box.setMaxWidth(520);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    /** White rounded box with an accent border while focused. Works for text fields, combo boxes and date pickers. */
    public static void styleInput(Control input) {
        input.setMinHeight(Theme.TOUCH);
        input.setMaxWidth(Double.MAX_VALUE);
        if (input instanceof TextInputControl text) {
            text.setFont(Theme.font(Theme.TEXT_M - 1));
            text.setPadding(new Insets(0, 14, 0, 14));
        }
        Runnable update = () -> {
            input.setBackground(Theme.fill(Theme.SURFACE, Theme.RADIUS_S));
            input.setBorder(Theme.border(input.isFocused() || input.isFocusWithin() ? Theme.ACCENT : Theme.LINE,
                    Theme.RADIUS_S, 2));
        };
        input.focusedProperty().addListener(o -> update.run());
        input.focusWithinProperty().addListener(o -> update.run());
        update.run();
    }

    /** Label + input + error message, stacked. */
    public static VBox field(String label, Control input, Label error) {
        Label caption = text(label, Theme.TEXT_S, FontWeight.BOLD, Theme.INK);
        caption.setLabelFor(input);
        input.setAccessibleText(label);
        VBox box = new VBox(6, caption, input);
        if (error != null) {
            box.getChildren().add(error);
        }
        return box;
    }

    /** Red error text under a field; hidden while empty. */
    public static Label errorLabel() {
        Label error = text("", Theme.TEXT_S, FontWeight.NORMAL, Theme.DANGER_TEXT);
        error.managedProperty().bind(error.visibleProperty());
        error.visibleProperty().bind(error.textProperty().isNotEmpty());
        return error;
    }
}
