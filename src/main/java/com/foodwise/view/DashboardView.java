package com.foodwise.view;

import com.foodwise.entity.FoodItem;
import com.foodwise.entity.Urgency;
import com.foodwise.service.FoodItemService;
import com.foodwise.service.Formats;
import com.foodwise.service.PriorityItem;
import com.foodwise.service.PriorityService;
import com.foodwise.service.RecipeMatch;
import com.foodwise.service.RecipeService;
import com.foodwise.service.StatsService;
import com.foodwise.service.WasteStats;
import com.foodwise.view.components.RecipeCard;
import com.foodwise.view.components.Theme;
import com.foodwise.view.components.Ui;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.AccessibleRole;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Home screen: freshness gauge, summary cards, "Use these first" and recipe picks. */
public class DashboardView extends Screen {

    private static final int GAUGE_SEGMENTS = 11;

    private final FoodItemService foodItems;
    private final PriorityService priority;
    private final RecipeService recipes;
    private final StatsService stats;

    public DashboardView(MainLayout shell, FoodItemService foodItems, PriorityService priority,
                         RecipeService recipes, StatsService stats) {
        super(shell);
        this.foodItems = foodItems;
        this.priority = priority;
        this.recipes = recipes;
        this.stats = stats;
        refresh();
    }

    @Override
    public void refresh() {
        LocalDate today = LocalDate.now();
        List<FoodItem> active = foodItems.findActive();
        WasteStats waste = stats.wasteStats(today);
        long expired = active.stream().filter(i -> i.urgency(today) == Urgency.EXPIRED).count();
        long expiringSoon = active.stream()
                .filter(i -> i.urgency(today) == Urgency.USE_TODAY || i.urgency(today) == Urgency.USE_SOON).count();
        long fresh = active.stream().filter(i -> i.urgency(today) == Urgency.FRESH).count();

        Label eyebrow = Ui.text(greeting() + ", " + shell.user().getDisplayName() + " · "
                + today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")), Theme.TEXT_S, FontWeight.BOLD, Theme.ACCENT_TEXT);
        VBox head = new VBox(4, eyebrow, Ui.title("Your kitchen today"));

        HBox statCards = new HBox(12,
                Ui.statCard("clock", String.valueOf(expiringSoon), "Expiring in " + Urgency.SOON_DAYS + " days"),
                Ui.statCard("trash-2", String.valueOf(expired), "Already expired"),
                Ui.statCard("chart-column", Formats.money(waste.costThisMonth()), "Wasted this month"));

        VBox left = new VBox(16, gauge(fresh, active.size(), expiringSoon), statCards);
        left.setPrefWidth(400);
        left.setMinWidth(360);
        VBox right = useFirst(today, active);
        HBox.setHgrow(right, Priority.ALWAYS);
        HBox dash = new HBox(24, left, right);

        getChildren().setAll(head, dash, recipePicks(today));
    }

    /** Segmented half-circle: share of pantry items that are still fresh. */
    private VBox gauge(long fresh, int total, long expiringSoon) {
        int percent = total == 0 ? 100 : Math.round(100f * fresh / total);
        int on = Math.round(GAUGE_SEGMENTS * percent / 100f);
        double radius = 110;
        double cx = 150;
        double cy = 140;
        Pane arc = new Pane();
        arc.setMinSize(300, 160);
        arc.setMaxSize(300, 160);
        for (int i = 0; i < GAUGE_SEGMENTS; i++) {
            double angle = -90 + i * (180.0 / (GAUGE_SEGMENTS - 1));
            double rad = Math.toRadians(angle);
            Rectangle segment = new Rectangle(14, 34);
            segment.setArcWidth(14);
            segment.setArcHeight(14);
            segment.setX(cx + radius * Math.sin(rad) - 7);
            segment.setY(cy - radius * Math.cos(rad) - 17);
            segment.setRotate(angle);
            segment.setFill(i < on ? Theme.ACCENT : Theme.SURFACE_2);
            arc.getChildren().add(segment);
        }
        VBox center = new VBox(0, Ui.icon("leaf", 20, Theme.ACCENT_TEXT),
                Ui.text(percent + "%", Theme.TEXT_XXL + 4, FontWeight.BOLD, Theme.INK),
                Ui.muted(fresh + " of " + total + " items fresh"));
        center.setAlignment(Pos.BOTTOM_CENTER);
        center.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        StackPane gauge = new StackPane(arc, center);
        StackPane.setAlignment(center, Pos.BOTTOM_CENTER);
        gauge.setAccessibleRole(AccessibleRole.TEXT);
        gauge.setAccessibleText(percent + "% of your pantry is fresh: " + fresh + " of " + total + " items");

        Label note = Ui.text(expiringSoon == 0 ? "Nothing urgent. Nice!" : expiringSoon + " item(s) need eating soon",
                Theme.TEXT_M - 1, FontWeight.BOLD, expiringSoon == 0 ? Theme.textColor(Urgency.FRESH) : Theme.ACCENT_TEXT);
        VBox card = Ui.card(Ui.heading("Pantry freshness"), gauge, note);
        card.setAlignment(Pos.TOP_CENTER);
        return card;
    }

    /** The top 5 items to eat first, with a reason each. */
    private VBox useFirst(LocalDate today, List<FoodItem> active) {
        List<PriorityItem> top = priority.eatFirst(active, today, 5);
        HBox header = sectionHeader(Ui.heading("Use these first"),
                Ui.pill(String.valueOf(top.size()), Theme.ACCENT_SOFT, Theme.ACCENT_TEXT),
                Ui.spacer(), Ui.link("See pantry", () -> shell.navigate(MainLayout.Page.PANTRY)));
        VBox list = new VBox(10);
        if (top.isEmpty()) {
            list.getChildren().add(Ui.emptyState("refrigerator", "Your pantry is empty", "Add food with the + button to get started."));
        }
        int rank = 1;
        for (PriorityItem p : top) {
            list.getChildren().add(priorityRow(rank++, p, today));
        }
        return new VBox(14, header, list);
    }

    private HBox priorityRow(int rank, PriorityItem p, LocalDate today) {
        FoodItem item = p.item();
        Urgency urgency = item.urgency(today);
        Label rankBadge = Ui.text(String.valueOf(rank), Theme.TEXT_S, FontWeight.BOLD, Theme.INK_2);
        rankBadge.setMinWidth(16);
        Node avatar = Ui.avatar(Ui.categoryIcon(item.getCategory(), 20, Theme.textColor(urgency)), 40, Theme.softColor(urgency));
        VBox text = new VBox(2, Ui.text(item.getName(), Theme.TEXT_M, FontWeight.BOLD, Theme.INK), Ui.muted(p.reason()));
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox row = new HBox(12, rankBadge, avatar, text, Ui.urgencyBadge(urgency),
                Ui.iconButton("check", "Mark " + item.getName() + " as eaten", () -> shell.markEaten(item)),
                Ui.iconButton("trash-2", "Mark " + item.getName() + " as wasted", () -> shell.markWasted(item)));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 10, 10, 18));
        row.setBackground(Theme.fill(Theme.SURFACE, Theme.RADIUS_M));
        row.setBorder(Theme.border(Theme.LINE, Theme.RADIUS_M, 1));
        return row;
    }

    private VBox recipePicks(LocalDate today) {
        List<RecipeMatch> picks = recipes.suggest(today).stream().filter(RecipeMatch::usesPantry).limit(3).toList();
        HBox header = sectionHeader(Ui.heading("Cook before it spoils"), Ui.spacer(),
                Ui.link("All recipes", () -> shell.navigate(MainLayout.Page.RECIPES)));
        if (picks.isEmpty()) {
            return new VBox(14, header, Ui.emptyState("chef-hat", "No matches yet", "Add a few ingredients and we'll suggest recipes."));
        }
        TilePane grid = Ui.grid(280);
        for (RecipeMatch match : picks) {
            grid.getChildren().add(new RecipeCard(match, () -> shell.openRecipe(match)));
        }
        return new VBox(14, header, grid);
    }

    private static String greeting() {
        int hour = LocalTime.now().getHour();
        if (hour < 12) return "Good morning";
        if (hour < 17) return "Good afternoon";
        return "Good evening";
    }
}
