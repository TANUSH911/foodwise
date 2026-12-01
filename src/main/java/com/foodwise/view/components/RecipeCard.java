package com.foodwise.view.components;

import com.foodwise.entity.Recipe;
import com.foodwise.entity.Urgency;
import com.foodwise.service.RecipeMatch;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.AccessibleRole;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;

import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Recipe tile: photo, time, "uses N expiring", difficulty and what's missing. Opens the recipe on click or Enter. */
public class RecipeCard extends VBox {

    private static final Map<String, Image> IMAGES = new ConcurrentHashMap<>();

    public RecipeCard(RecipeMatch match, Runnable onOpen) {
        Recipe recipe = match.recipe();

        StackPane photo = photo(recipe, 160, Theme.RADIUS_L);
        HBox pills = new HBox(6);
        pills.setPadding(new Insets(12));
        pills.setMouseTransparent(true);
        if (recipe.getPrepMinutes() != null) {
            pills.getChildren().add(pillWithIcon("clock", recipe.getPrepMinutes() + " min", Theme.SURFACE, Theme.INK));
        }
        if (match.expiringUsed() > 0) {
            pills.getChildren().add(pillWithIcon("flame", "Uses " + match.expiringUsed() + " expiring", Theme.ACCENT, Theme.INK));
        }
        photo.getChildren().add(pills);
        StackPane.setAlignment(pills, Pos.TOP_LEFT);

        VBox body = new VBox(4, Ui.text(recipe.getName(), Theme.TEXT_L - 1, FontWeight.BOLD, Theme.INK),
                Ui.muted(recipe.getCuisine() + " · uses " + match.usedItems().size() + " of "
                        + recipe.getIngredients().size() + " ingredients from your pantry"));
        VBox.setVgrow(body, Priority.ALWAYS);

        boolean ready = match.missing().isEmpty();
        Label missing = Ui.text(ready ? "You have everything" : "Missing: " + String.join(", ", match.missing()),
                Theme.TEXT_S, ready ? FontWeight.BOLD : FontWeight.NORMAL,
                ready ? Theme.textColor(Urgency.FRESH) : Theme.INK_2);
        VBox foot = new VBox(8, difficulty(recipe.getDifficulty()), missing);

        VBox content = new VBox(12, body, foot);
        content.setPadding(new Insets(16, 18, 18, 18));
        VBox.setVgrow(content, Priority.ALWAYS);
        getChildren().addAll(photo, content);

        setBackground(Theme.fill(Theme.SURFACE, Theme.RADIUS_L));
        setEffect(Theme.shadow());
        setCursor(Cursor.HAND);
        setFocusTraversable(true);
        setAccessibleRole(AccessibleRole.BUTTON);
        setAccessibleText("Open recipe " + recipe.getName());
        setOnMouseClicked(e -> onOpen.run());
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                onOpen.run();
            }
        });
        Runnable outline = () -> setBorder(Theme.border(isFocusVisible() ? Theme.INK : isHover() ? Theme.ACCENT : Theme.LINE,
                Theme.RADIUS_L, 2));
        hoverProperty().addListener(o -> outline.run());
        focusVisibleProperty().addListener(o -> outline.run());
        outline.run();
    }

    private static HBox pillWithIcon(String icon, String text, javafx.scene.paint.Color background, javafx.scene.paint.Color color) {
        HBox pill = new HBox(5, Ui.icon(icon, 14, color), Ui.text(text, Theme.TEXT_XS, FontWeight.BOLD, color));
        pill.setAlignment(Pos.CENTER_LEFT);
        pill.setPadding(new Insets(4, 10, 4, 8));
        pill.setBackground(Theme.fill(background, Theme.PILL));
        pill.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return pill;
    }

    /**
     * The recipe photo, cropped to fill the box, with rounded top corners.
     * Photos ship inside the app (src/main/resources/images), so they work offline.
     */
    public static StackPane photo(Recipe recipe, double height, double radius) {
        StackPane box = new StackPane(Ui.icon("chef-hat", 40, Theme.ACCENT_TEXT));
        box.setMinHeight(height);
        box.setPrefHeight(height);
        box.setMaxHeight(height);
        box.setMinWidth(0);
        box.setBackground(Theme.fill(Theme.ACCENT_SOFT, 0));

        Image image = image(recipe.getImageUrl());
        if (image != null) {
            ImageView view = new ImageView(image);
            view.setManaged(false); // the box decides the size; the picture just fills it
            view.setSmooth(true);
            view.setFitHeight(height);
            box.widthProperty().addListener((obs, old, width) -> {
                view.setFitWidth(width.doubleValue());
                view.setViewport(cover(image, width.doubleValue(), height));
            });
            box.getChildren().add(view);
        }
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(box.widthProperty());
        clip.setHeight(height + radius); // round only the top corners
        clip.setArcWidth(radius * 2);
        clip.setArcHeight(radius * 2);
        box.setClip(clip);
        return box;
    }

    private static Image image(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        return IMAGES.computeIfAbsent(path, p -> {
            URL url = RecipeCard.class.getResource("/" + p);
            return url == null ? null : new Image(url.toExternalForm(), 0, 0, true, true);
        });
    }

    /** The centred part of the image with the box's shape (like CSS object-fit: cover). */
    private static Rectangle2D cover(Image image, double width, double height) {
        double target = width / height;
        double w = image.getWidth();
        double h = image.getHeight();
        if (w / h > target) {
            double cropped = h * target;
            return new Rectangle2D((w - cropped) / 2, 0, cropped, h);
        }
        double cropped = w / target;
        return new Rectangle2D(0, (h - cropped) / 2, w, cropped);
    }

    /** "Easy ▮▯▯" level bars; the word is always shown so it isn't colour-only. */
    static HBox difficulty(String level) {
        String word = level == null ? "Easy" : level;
        int on = switch (word) {
            case "Hard" -> 3;
            case "Medium" -> 2;
            default -> 1;
        };
        HBox box = new HBox(3);
        box.setAlignment(Pos.CENTER_LEFT);
        for (int i = 1; i <= 3; i++) {
            Region bar = new Region();
            bar.setMinSize(5, 6 + 3 * i);
            bar.setMaxSize(5, 6 + 3 * i);
            bar.setBackground(Theme.fill(i <= on ? Theme.INK : Theme.SURFACE_2, 2));
            box.getChildren().add(bar);
        }
        Label text = Ui.text(word, Theme.TEXT_S, FontWeight.BOLD, Theme.INK);
        HBox.setMargin(text, new Insets(0, 0, 0, 5));
        box.getChildren().add(text);
        box.setAlignment(Pos.BOTTOM_LEFT);
        return box;
    }
}
