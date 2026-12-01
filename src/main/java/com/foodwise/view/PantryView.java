package com.foodwise.view;

import com.foodwise.entity.FoodCategory;
import com.foodwise.entity.FoodItem;
import com.foodwise.entity.Urgency;
import com.foodwise.service.FoodItemService;
import com.foodwise.view.components.AppDialog;
import com.foodwise.view.components.FoodItemCard;
import com.foodwise.view.components.Theme;
import com.foodwise.view.components.Ui;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Pantry list: search, filter by category and urgency, colour-coded cards, most urgent first. */
public class PantryView extends Screen {

    private final FoodItemService foodItems;
    private final TextField search = Ui.textField("Search your pantry");
    private final FlowPane categoryChips = new FlowPane(8, 8);
    private final FlowPane urgencyChips = new FlowPane(8, 8);
    private final TilePane cards = Ui.grid(300);
    private final VBox results = new VBox();
    private final Label subtitle = Ui.muted("");

    private List<FoodItem> items = List.of();
    private FoodCategory categoryFilter;   // null = all
    private Urgency urgencyFilter;         // null = all

    public PantryView(MainLayout shell, FoodItemService foodItems) {
        super(shell);
        this.foodItems = foodItems;

        search.textProperty().addListener(o -> render());
        categoryChips.setAccessibleText("Filter by category");
        urgencyChips.setAccessibleText("Filter by urgency");

        getChildren().addAll(
                pageHeader(titleBlock("Pantry", subtitle),
                        Ui.primary("Add item", "plus", () -> shell.openItemForm(new FoodItem()))),
                new VBox(12, Ui.searchBox(search, "Search your pantry"), categoryChips, urgencyChips),
                results);
        refresh();
    }

    @Override
    public void refresh() {
        items = foodItems.findActive();
        render();
    }

    private void render() {
        LocalDate today = LocalDate.now();
        subtitle.setText(items.size() + " items · most urgent first");
        renderChips(today);

        String query = search.getText() == null ? "" : search.getText().trim().toLowerCase(Locale.ROOT);
        List<FoodItem> visible = items.stream()
                .filter(i -> categoryFilter == null || i.getCategory() == categoryFilter)
                .filter(i -> urgencyFilter == null || i.urgency(today) == urgencyFilter)
                .filter(i -> query.isEmpty() || i.getName().toLowerCase(Locale.ROOT).contains(query))
                .sorted(Comparator.comparing((FoodItem i) -> i.urgency(today)).thenComparing(FoodItem::getExpiryDate))
                .toList();

        if (visible.isEmpty()) {
            results.getChildren().setAll(items.isEmpty()
                    ? Ui.emptyState("refrigerator", "Your pantry is empty", "Add your groceries with the + button.")
                    : Ui.emptyState("search", "No matches", "Try another search or clear the filters."));
            return;
        }
        FoodItemCard.Actions actions = new FoodItemCard.Actions(
                shell::markEaten, shell::markWasted, shell::openItemForm, this::confirmDelete);
        cards.getChildren().setAll(visible.stream().map(item -> new FoodItemCard(item, today, actions)).toList());
        results.getChildren().setAll(cards);
    }

    private void renderChips(LocalDate today) {
        categoryChips.getChildren().setAll(Ui.chip(null, "All", null, categoryFilter == null, () -> select(null, urgencyFilter)));
        for (FoodCategory c : FoodCategory.values()) {
            long n = items.stream().filter(i -> i.getCategory() == c).count();
            if (n > 0) {
                boolean selected = c == categoryFilter;
                categoryChips.getChildren().add(Ui.chip(Ui.categoryIcon(c, 16, selected ? Theme.ON_DARK : Theme.INK),
                        c.getLabel(), n, selected, () -> select(c, urgencyFilter)));
            }
        }
        urgencyChips.getChildren().setAll(Ui.chip(null, "Any urgency", null, urgencyFilter == null, () -> select(categoryFilter, null)));
        for (Urgency u : Urgency.values()) {
            long n = items.stream().filter(i -> i.urgency(today) == u).count();
            urgencyChips.getChildren().add(Ui.chip(new Circle(5, Theme.color(u)), u.getLabel(), n, u == urgencyFilter,
                    () -> select(categoryFilter, u)));
        }
    }

    private void select(FoodCategory category, Urgency urgency) {
        categoryFilter = category;
        urgencyFilter = urgency;
        render();
    }

    private void confirmDelete(FoodItem item) {
        AppDialog dialog = new AppDialog(getScene().getWindow(), "Delete " + item.getName() + "?", 440);
        dialog.addContent(Ui.body("Delete is for mistakes. If the food went bad, mark it as Wasted instead so it counts in your stats."));
        dialog.addButtons(Ui.ghost("Cancel", null, dialog::close), Ui.danger("Delete", () -> {
            foodItems.delete(item);
            dialog.close();
            shell.toasts().show(item.getName() + " deleted");
            refresh();
        }));
        dialog.show();
    }
}
