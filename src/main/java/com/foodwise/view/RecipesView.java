package com.foodwise.view;

import com.foodwise.service.RecipeMatch;
import com.foodwise.service.RecipeService;
import com.foodwise.view.components.RecipeCard;
import com.foodwise.view.components.Ui;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/** Recipe suggestions ranked by how many soon-to-expire ingredients they rescue. */
public class RecipesView extends Screen {

    private enum Filter {
        ALL("All recipes", m -> true),
        EXPIRING("Uses expiring food", m -> m.expiringUsed() > 0),
        READY("Nothing missing", m -> m.missing().isEmpty());

        final String label;
        final Predicate<RecipeMatch> test;

        Filter(String label, Predicate<RecipeMatch> test) {
            this.label = label;
            this.test = test;
        }
    }

    private final RecipeService recipes;
    private final TextField search = Ui.textField("Search any recipe or ingredient");
    private final FlowPane chips = new FlowPane(8, 8);
    private final TilePane grid = Ui.grid(280);
    private final VBox results = new VBox();
    private List<RecipeMatch> matches = List.of();
    private Filter filter = Filter.ALL;

    public RecipesView(MainLayout shell, RecipeService recipes) {
        super(shell);
        this.recipes = recipes;

        search.textProperty().addListener(o -> render());

        getChildren().addAll(
                pageHeader(titleBlock("Recipes", Ui.muted("Ranked by how many of your soon-to-expire ingredients each recipe uses."))),
                new VBox(12, Ui.searchBox(search, "Search recipes"), chips),
                results);
        refresh();
    }

    @Override
    public void refresh() {
        matches = recipes.suggest(LocalDate.now());
        render();
    }

    private void render() {
        chips.getChildren().clear();
        for (Filter f : Filter.values()) {
            chips.getChildren().add(Ui.chip(null, f.label, matches.stream().filter(f.test).count(), f == filter, () -> {
                filter = f;
                render();
            }));
        }

        String query = search.getText() == null ? "" : search.getText().trim().toLowerCase(Locale.ROOT);
        List<RecipeMatch> visible = matches.stream()
                .filter(filter.test)
                .filter(m -> query.isEmpty() || m.recipe().getName().toLowerCase(Locale.ROOT).contains(query)
                        || m.recipe().getIngredients().stream().anyMatch(i -> i.getName().contains(query)))
                .toList();

        if (visible.isEmpty()) {
            results.getChildren().setAll(Ui.emptyState("chef-hat", "No recipes found", "Try another search or filter."));
            return;
        }
        grid.getChildren().setAll(visible.stream().map(m -> new RecipeCard(m, () -> shell.openRecipe(m))).toList());
        results.getChildren().setAll(grid);
    }
}
