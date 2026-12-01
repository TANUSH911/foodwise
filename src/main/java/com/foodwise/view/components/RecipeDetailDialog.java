package com.foodwise.view.components;

import com.foodwise.entity.FoodItem;
import com.foodwise.entity.Recipe;
import com.foodwise.entity.RecipeIngredient;
import com.foodwise.entity.Urgency;
import com.foodwise.service.IngredientMatcher;
import com.foodwise.service.RecipeMatch;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.FontWeight;
import javafx.stage.Window;

import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Collectors;

/** Full recipe: photo, facts, ingredients (have / missing), directions and the "Cook this" button. */
public class RecipeDetailDialog extends AppDialog {

    public RecipeDetailDialog(Window owner, RecipeMatch match, LocalDate today, Runnable onCook) {
        super(owner, match.recipe().getName(), 640, false);
        Recipe recipe = match.recipe();

        HBox facts = new HBox(10,
                fact(recipe.getPrepMinutes() == null ? "-" : recipe.getPrepMinutes() + " min", "Time"),
                fact(recipe.getServings() == null ? "-" : String.valueOf(recipe.getServings()), "Servings"),
                fact(recipe.getDifficulty() == null ? "Easy" : recipe.getDifficulty(), "Difficulty"));

        VBox inner = new VBox(14,
                new VBox(2, Ui.text(recipe.getName(), Theme.TEXT_XL, FontWeight.BOLD, Theme.INK), Ui.muted(recipe.getCuisine())),
                facts);
        inner.setPadding(new Insets(20, 24, 8, 24));

        if (match.expiringUsed() > 0) {
            String names = match.usedItems().stream()
                    .filter(i -> i.daysLeft(today) <= Urgency.SOON_DAYS)
                    .map(FoodItem::getName).collect(Collectors.joining(", "));
            HBox callout = new HBox(10, Ui.icon("flame", 18, Theme.ACCENT_TEXT), Ui.text("Rescues " + match.expiringUsed()
                    + " item(s) that expire soon: " + names, Theme.TEXT_M - 1, FontWeight.BOLD, Theme.ACCENT_TEXT));
            callout.setAlignment(Pos.CENTER_LEFT);
            callout.setPadding(new Insets(12, 14, 12, 14));
            callout.setBackground(Theme.fill(Theme.ACCENT_SOFT, Theme.RADIUS_M));
            inner.getChildren().add(callout);
        }

        VBox ingredients = new VBox(4);
        for (RecipeIngredient ingredient : recipe.getIngredients()) {
            Optional<FoodItem> have = match.usedItems().stream()
                    .filter(item -> IngredientMatcher.matches(item.getName(), ingredient.getName()))
                    .findFirst();
            String label = capitalize(ingredient.getName()) + (ingredient.getAmount() == null ? "" : " · " + ingredient.getAmount());
            String note = have.map(item -> "In pantry · " + Urgency.describe(item.daysLeft(today)).toLowerCase()).orElse("Missing");
            HBox row = new HBox(10,
                    Ui.avatar(Ui.icon(have.isPresent() ? "check" : "x", 14, have.isPresent() ? Theme.textColor(Urgency.FRESH) : Theme.INK_2),
                            24, have.isPresent() ? Theme.softColor(Urgency.FRESH) : Theme.SURFACE_2),
                    Ui.body(label), Ui.spacer(),
                    Ui.text(note, Theme.TEXT_S, have.isPresent() ? FontWeight.BOLD : FontWeight.NORMAL,
                            have.isPresent() ? Theme.textColor(Urgency.FRESH) : Theme.INK_2));
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(6, 0, 6, 0));
            ingredients.getChildren().add(row);
        }

        inner.getChildren().addAll(Ui.heading("Ingredients"), ingredients,
                Ui.muted("Plus salt, oil and spices from your shelf."),
                Ui.heading("Directions"), Ui.body(recipe.getInstructions()));

        body().setPadding(new Insets(0, 0, 16, 0));
        addContent(RecipeCard.photo(recipe, 220, 0), inner);

        Button cook = Ui.primary("Cook this", "chef-hat", () -> {
            onCook.run();
            close();
        });
        HBox.setHgrow(cook, Priority.NEVER);
        if (match.usedItems().isEmpty()) {
            cook.setDisable(true);
            addButtons(Ui.muted("None of the ingredients are in your pantry"), Ui.spacer());
        } else {
            cook.setTooltip(new Tooltip("Marks " + match.usedItems().size() + " pantry item(s) as eaten"));
        }
        addButtons(Ui.ghost("Close", null, this::close), cook);
    }

    private static VBox fact(String value, String label) {
        VBox fact = new VBox(2, Ui.text(value, Theme.TEXT_M, FontWeight.BOLD, Theme.INK), Ui.muted(label));
        fact.setPadding(new Insets(10, 16, 10, 16));
        fact.setBackground(Theme.fill(Theme.BG, Theme.RADIUS_M));
        HBox.setHgrow(fact, Priority.ALWAYS);
        fact.setMaxWidth(Double.MAX_VALUE);
        return fact;
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
