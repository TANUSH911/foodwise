package com.foodwise.view;

import com.foodwise.repository.CategoryWaste;
import com.foodwise.repository.MonthlyWaste;
import com.foodwise.service.Formats;
import com.foodwise.service.StatsService;
import com.foodwise.service.WasteStats;
import com.foodwise.view.components.Theme;
import com.foodwise.view.components.Ui;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.AccessibleRole;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Waste statistics. The charts are plain JavaFX shapes (no chart library): one series per chart,
 * the value printed on every bar, and a tooltip with the cost.
 */
public class StatsView extends Screen {

    private static final double CHART_HEIGHT = 200;

    private final StatsService stats;

    public StatsView(MainLayout shell, StatsService stats) {
        super(shell);
        this.stats = stats;
        refresh();
    }

    @Override
    public void refresh() {
        WasteStats s = stats.wasteStats(LocalDate.now());

        HBox cards = new HBox(12,
                Ui.statCard("trash-2", String.valueOf(s.wastedThisMonth()), "Items wasted this month"),
                Ui.statCard("chart-column", Formats.money(s.costThisMonth()), "Money wasted this month"),
                Ui.statCard("leaf", s.wastePercent() + "%", "Of finished food was wasted"));

        HBox insight = new HBox(14, Ui.avatar(Ui.icon("sparkles", 20, Theme.ACCENT_TEXT), 40, Theme.ACCENT_SOFT),
                Ui.text(s.insight(), Theme.TEXT_M, FontWeight.BOLD, Theme.INK));
        insight.setAlignment(Pos.CENTER_LEFT);
        insight.setPadding(new Insets(16, 20, 16, 20));
        insight.setBackground(Theme.fill(Theme.SURFACE, Theme.RADIUS_L));
        insight.setBorder(Theme.border(Theme.LINE, Theme.RADIUS_L, 1));

        VBox monthly = monthlyChart(s);
        VBox byCategory = categoryChart(s);
        HBox.setHgrow(monthly, Priority.ALWAYS);
        HBox.setHgrow(byCategory, Priority.ALWAYS);
        monthly.setPrefWidth(0);
        byCategory.setPrefWidth(0);
        HBox charts = new HBox(16, monthly, byCategory);

        getChildren().setAll(
                pageHeader(titleBlock("Waste stats", Ui.muted("Your food waste over the last " + StatsService.MONTHS + " months."))),
                cards, insight, charts, consumedVsWasted(s));
    }

    private VBox monthlyChart(WasteStats s) {
        long max = Math.max(1, s.monthly().stream().mapToLong(MonthlyWaste::items).max().orElse(1));
        HBox columns = new HBox(8);
        columns.setAlignment(Pos.BOTTOM_CENTER);
        columns.setMinHeight(CHART_HEIGHT + 48);
        for (MonthlyWaste m : s.monthly()) {
            String month = m.yearMonth().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            Region bar = new Region();
            double height = Math.max(m.items() == 0 ? 0 : 4, CHART_HEIGHT * m.items() / max);
            bar.setMinSize(32, height);
            bar.setMaxSize(40, height);
            bar.setBackground(new javafx.scene.layout.Background(new javafx.scene.layout.BackgroundFill(
                    Theme.CHART_WASTED, new CornerRadii(6, 6, 0, 0, false), Insets.EMPTY)));
            VBox column = new VBox(6, Ui.text(String.valueOf(m.items()), Theme.TEXT_S, FontWeight.BOLD, Theme.INK),
                    bar, Ui.muted(month));
            column.setAlignment(Pos.BOTTOM_CENTER);
            HBox.setHgrow(column, Priority.ALWAYS);
            column.setMaxWidth(Double.MAX_VALUE);
            String detail = month + " " + m.year() + ": " + m.items() + " item(s) wasted, " + Formats.money(m.cost());
            tooltip(column, detail);
            columns.getChildren().add(column);
        }
        return chartCard("Items wasted per month", "Point at a bar for the cost", columns);
    }

    private VBox categoryChart(WasteStats s) {
        VBox bars = new VBox(12);
        if (s.byCategory().isEmpty()) {
            bars.getChildren().add(Ui.muted("No waste recorded. Great job!"));
        }
        long max = s.byCategory().stream().mapToLong(CategoryWaste::items).max().orElse(1);
        for (CategoryWaste c : s.byCategory()) {
            Label name = Ui.text(c.category().getLabel(), Theme.TEXT_S, FontWeight.NORMAL, Theme.INK);
            name.setMinWidth(120);
            name.setPrefWidth(120);
            Region fill = new Region();
            fill.setBackground(Theme.fill(Theme.CHART_WASTED, 6));
            Region track = new Region();
            track.setBackground(Theme.fill(Theme.SURFACE_2, 6));
            StackPane bar = new StackPane(track, fill);
            bar.setAlignment(Pos.CENTER_LEFT);
            bar.setMinHeight(14);
            bar.setMaxHeight(14);
            fill.maxWidthProperty().bind(bar.widthProperty().multiply((double) c.items() / max));
            HBox.setHgrow(bar, Priority.ALWAYS);
            Label value = Ui.text(String.valueOf(c.items()), Theme.TEXT_S, FontWeight.BOLD, Theme.INK);
            value.setMinWidth(24);
            HBox row = new HBox(12, name, bar, value);
            row.setAlignment(Pos.CENTER_LEFT);
            tooltip(row, c.category().getLabel() + ": " + c.items() + " item(s), " + Formats.money(c.cost()));
            bars.getChildren().add(row);
        }
        return chartCard("Waste by category", "Number of items, last " + StatsService.MONTHS + " months", bars);
    }

    private VBox consumedVsWasted(WasteStats s) {
        long total = s.consumedTotal() + s.wastedTotal();
        int wastedPct = s.wastePercent();
        int eatenPct = total == 0 ? 0 : 100 - wastedPct;
        Region eaten = new Region();
        eaten.setBackground(Theme.fill(Theme.CHART_CONSUMED, 0));
        Region wasted = new Region();
        wasted.setBackground(Theme.fill(Theme.CHART_WASTED, 0));
        HBox split = new HBox(2, eaten, wasted);
        split.setMinHeight(20);
        split.setBackground(Theme.fill(Theme.SURFACE_2, 0));
        eaten.prefWidthProperty().bind(split.widthProperty().multiply(eatenPct / 100.0));
        wasted.prefWidthProperty().bind(split.widthProperty().multiply(wastedPct / 100.0));
        StackPane rounded = new StackPane(split);
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
        clip.widthProperty().bind(rounded.widthProperty());
        clip.heightProperty().bind(rounded.heightProperty());
        clip.setArcWidth(20);
        clip.setArcHeight(20);
        rounded.setClip(clip);
        rounded.setAccessibleRole(AccessibleRole.TEXT);
        rounded.setAccessibleText(s.consumedTotal() + " eaten and " + s.wastedTotal() + " wasted");

        HBox legend = new HBox(24,
                legendItem(Theme.CHART_CONSUMED, "Eaten: " + s.consumedTotal() + " (" + eatenPct + "%)"),
                legendItem(Theme.CHART_WASTED, "Wasted: " + s.wastedTotal() + " (" + wastedPct + "%)"));
        return chartCard("Eaten vs wasted", "All finished items", new VBox(12, rounded, legend));
    }

    private static HBox legendItem(Color color, String text) {
        Region swatch = new Region();
        swatch.setMinSize(12, 12);
        swatch.setMaxSize(12, 12);
        swatch.setBackground(Theme.fill(color, 3));
        HBox item = new HBox(8, swatch, Ui.text(text, Theme.TEXT_S, FontWeight.BOLD, Theme.INK));
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }

    private static VBox chartCard(String title, String subtitle, Node chart) {
        VBox card = Ui.card(new VBox(2, Ui.heading(title), Ui.muted(subtitle)), chart);
        card.setSpacing(18);
        return card;
    }

    private static void tooltip(Region node, String text) {
        Tooltip tip = new Tooltip(text);
        tip.setShowDelay(Duration.millis(150));
        Tooltip.install(node, tip);
        node.setAccessibleText(text);
        node.setAccessibleRole(AccessibleRole.TEXT);
    }
}
