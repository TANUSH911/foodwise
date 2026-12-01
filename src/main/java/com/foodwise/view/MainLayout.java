package com.foodwise.view;

import com.foodwise.entity.AppUser;
import com.foodwise.entity.CookLog;
import com.foodwise.entity.FoodItem;
import com.foodwise.entity.Notification;
import com.foodwise.entity.Urgency;
import com.foodwise.service.FoodItemService;
import com.foodwise.service.NotificationService;
import com.foodwise.service.PriorityService;
import com.foodwise.service.RecipeMatch;
import com.foodwise.service.RecipeService;
import com.foodwise.service.StatsService;
import com.foodwise.view.components.AppDialog;
import com.foodwise.view.components.ItemFormDialog;
import com.foodwise.view.components.RecipeDetailDialog;
import com.foodwise.view.components.Theme;
import com.foodwise.view.components.Toasts;
import com.foodwise.view.components.Ui;
import jakarta.validation.Validator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.stage.Window;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * The main window after sign-in: header (brand, navigation, "+" button, alerts bell, user),
 * the current screen, and toasts on top. Also holds the actions several screens share
 * (add/edit an item, mark eaten or wasted with Undo, cook a recipe).
 * A new instance is made for every sign-in (prototype scope).
 */
@Component
@Scope("prototype")
public class MainLayout extends StackPane {

    /** The screens reachable from the navigation bar. */
    public enum Page {
        HOME("Home", "house"),
        PANTRY("Pantry", "refrigerator"),
        RECIPES("Recipes", "chef-hat"),
        STATS("Stats", "chart-column");

        final String label;
        final String icon;

        Page(String label, String icon) {
            this.label = label;
            this.icon = icon;
        }
    }

    private static final DateTimeFormatter ALERT_TIME = DateTimeFormatter.ofPattern("d MMM, h:mm a");

    private final FoodItemService foodItems;
    private final PriorityService priority;
    private final RecipeService recipes;
    private final StatsService stats;
    private final NotificationService notifications;
    private final TrayNotifier tray;
    private final Validator validator;

    private final HBox nav = new HBox(4);
    private final StackPane content = new StackPane();
    private final Toasts toasts = new Toasts();
    private final Button bell = Ui.iconButton("bell", "Expiry alerts", this::openAlerts);
    private final Label bellBadge = Ui.pill("", Theme.DANGER, Color.WHITE);
    private final Label userName = Ui.text("", Theme.TEXT_S, FontWeight.BOLD, Theme.INK);

    {
        userName.setWrapText(false);
    }

    private AppUser user;
    private Runnable onLogout;
    private Page page;
    private Screen current;

    public MainLayout(FoodItemService foodItems, PriorityService priority, RecipeService recipes,
                      StatsService stats, NotificationService notifications, TrayNotifier tray, Validator validator) {
        this.foodItems = foodItems;
        this.priority = priority;
        this.recipes = recipes;
        this.stats = stats;
        this.notifications = notifications;
        this.tray = tray;
        this.validator = validator;

        BorderPane frame = new BorderPane(content);
        frame.setTop(header());
        frame.setBackground(Theme.fill(Theme.BG, 0));
        getChildren().addAll(frame, toasts);
        StackPane.setAlignment(toasts, Pos.TOP_RIGHT);
    }

    /** Shows the app for this user, starting on Home. {@code onLogout} returns to the sign-in screen. */
    public void open(AppUser user, Runnable onLogout) {
        this.user = user;
        this.onLogout = onLogout;
        userName.setText(user.getDisplayName());
        tray.setOnAlert(this::updateBell);
        navigate(Page.HOME);
        long unread = notifications.unreadCount();
        if (unread > 0) {
            toasts.warning("You have " + unread + " expiry alert" + (unread == 1 ? "" : "s") + ". Click the bell to see them.");
        }
    }

    public AppUser user() {
        return user;
    }

    public Toasts toasts() {
        return toasts;
    }

    public void navigate(Page target) {
        page = target;
        current = switch (target) {
            case HOME -> new DashboardView(this, foodItems, priority, recipes, stats);
            case PANTRY -> new PantryView(this, foodItems);
            case RECIPES -> new RecipesView(this, recipes);
            case STATS -> new StatsView(this, stats);
        };
        StackPane centered = new StackPane(current);
        centered.setAlignment(Pos.TOP_CENTER);
        content.getChildren().setAll(Ui.scroll(centered, Theme.BG));
        drawNav();
        updateBell();
    }

    /** Reload the visible screen after data changed (e.g. an item was added from the header). */
    public void refreshCurrentView() {
        current.refresh();
        updateBell();
    }

    // ---------- actions shared by several screens ----------

    /** Add (item without id) or edit form. Saves, tells the user, and refreshes the screen. */
    public void openItemForm(FoodItem item) {
        boolean isNew = item.getId() == null;
        new ItemFormDialog(window(), item, validator, edited -> {
            FoodItem saved = foodItems.save(edited);
            long days = saved.daysLeft(LocalDate.now());
            if (!isNew) {
                toasts.show("Saved " + saved.getName());
            } else if (days <= NotificationService.ALERT_DAYS) {
                toasts.warning("Added " + saved.getName() + ". Heads up: it " + Urgency.describe(days).toLowerCase() + "!");
            } else {
                toasts.show("Added " + saved.getName() + " to your pantry");
            }
            refreshCurrentView();
        }).show();
    }

    public void markEaten(FoodItem item) {
        foodItems.markConsumed(item);
        undoable(item.getName() + " marked as eaten", item);
    }

    public void markWasted(FoodItem item) {
        foodItems.markWasted(item);
        undoable(item.getName() + " marked as wasted", item);
    }

    private void undoable(String message, FoodItem item) {
        refreshCurrentView();
        toasts.undo(message, () -> {
            foodItems.restore(List.of(item));
            refreshCurrentView();
        });
    }

    /** Recipe details; "Cook this" marks the used pantry items as eaten, with Undo. */
    public void openRecipe(RecipeMatch match) {
        LocalDate today = LocalDate.now();
        new RecipeDetailDialog(window(), match, today, () -> {
            CookLog cooked = recipes.cook(match, today);
            refreshCurrentView();
            toasts.undo("Enjoy! " + match.usedItems().size() + " item(s) marked as eaten", () -> {
                recipes.uncook(cooked);
                refreshCurrentView();
            });
        }).show();
    }

    // ---------- header ----------

    private HBox header() {
        Button brand = new Button();
        brand.setGraphic(LoginView.brand());
        brand.setAccessibleText("FoodWise home");
        brand.setOnAction(e -> navigate(Page.HOME));
        Ui.paint(brand, Color.TRANSPARENT, Color.TRANSPARENT, Theme.INK, null, Theme.RADIUS_S);
        brand.setPadding(new Insets(0, 6, 0, 0));
        brand.setMinWidth(Button.USE_PREF_SIZE);

        nav.setAlignment(Pos.CENTER);
        nav.setMinWidth(HBox.USE_PREF_SIZE);
        nav.setPadding(new Insets(5));
        nav.setBackground(Theme.fill(Theme.DARK, Theme.PILL));
        nav.setAccessibleText("Main navigation");

        StackPane bellBox = new StackPane(bell, bellBadge);
        bellBox.setMaxSize(StackPane.USE_PREF_SIZE, StackPane.USE_PREF_SIZE);
        StackPane.setAlignment(bellBadge, Pos.TOP_RIGHT);
        bellBadge.setPadding(new Insets(1, 6, 1, 6));
        bellBadge.setMouseTransparent(true);

        HBox userChip = new HBox(8, Ui.avatar(Ui.icon("user", 16, Theme.INK), 32, Theme.SURFACE_2), userName);
        userChip.setAlignment(Pos.CENTER_LEFT);
        Button logout = Ui.iconButton("log-out", "Sign out", () -> {
            tray.setOnAlert(null);
            onLogout.run();
        });

        HBox right = new HBox(6, bellBox, userChip, logout);
        right.setAlignment(Pos.CENTER_RIGHT);
        right.setMinWidth(HBox.USE_PREF_SIZE);

        HBox header = new HBox(16, brand, Ui.spacer(), nav, Ui.spacer(), right);
        header.setAlignment(Pos.CENTER);
        header.setFillHeight(false);
        header.setPadding(new Insets(14, 28, 14, 28));
        // On narrow windows (e.g. a laptop at 125% scaling) drop the name to keep the navigation readable.
        userName.visibleProperty().bind(header.widthProperty().greaterThan(1100));
        userName.managedProperty().bind(userName.visibleProperty());
        return header;
    }

    private void drawNav() {
        nav.getChildren().clear();
        for (Page p : Page.values()) {
            if (p == Page.RECIPES) {
                Button add = Ui.iconButton("plus", "Add food item", () -> openItemForm(new FoodItem()));
                add.setGraphic(Ui.icon("plus", 22, Theme.INK));
                Ui.paint(add, Theme.ACCENT, Color.web("#ee8448"), Theme.INK, null, Theme.PILL);
                HBox.setMargin(add, new Insets(0, 6, 0, 6));
                nav.getChildren().add(add);
            }
            boolean active = p == page;
            Button link = new Button(p.label);
            link.setGraphic(Ui.icon(p.icon, 18, active ? Theme.INK : Theme.ON_DARK_2));
            link.setGraphicTextGap(8);
            link.setFont(Theme.font(FontWeight.BOLD, Theme.TEXT_S + 1));
            link.setPadding(new Insets(0, 18, 0, 16));
            link.setMinWidth(Button.USE_PREF_SIZE);
            link.setAccessibleText(p.label + (active ? ", current page" : ""));
            link.setOnAction(e -> navigate(p));
            Ui.paint(link, active ? Theme.SURFACE : Color.TRANSPARENT,
                    active ? Theme.SURFACE : Color.web("#ffffff", 0.08),
                    active ? Theme.INK : Theme.ON_DARK_2, null, Theme.PILL);
            nav.getChildren().add(link);
        }
    }

    private void updateBell() {
        long unread = notifications.unreadCount();
        bellBadge.setText(String.valueOf(unread));
        bellBadge.setVisible(unread > 0);
        bell.setAccessibleText("Expiry alerts, " + unread + " unread");
    }

    private void openAlerts() {
        AppDialog dialog = new AppDialog(window(), "Expiry alerts", 460);
        List<Notification> latest = notifications.latest();
        if (latest.isEmpty()) {
            dialog.addContent(Ui.muted("No alerts yet. We'll let you know when something is about to expire."));
        }
        for (Notification n : latest) {
            boolean unread = !n.isRead();
            VBox text = new VBox(2, Ui.text(n.getMessage(), Theme.TEXT_M - 1,
                    unread ? FontWeight.BOLD : FontWeight.NORMAL, Theme.INK), Ui.muted(n.getCreatedAt().format(ALERT_TIME)));
            HBox row = new HBox(12, Ui.avatar(Ui.icon("clock", 18, unread ? Theme.ACCENT_TEXT : Theme.INK_2), 36,
                    unread ? Theme.ACCENT_SOFT : Theme.SURFACE_2), text, Ui.spacer());
            if (unread) {
                row.getChildren().add(Ui.pill("New", Theme.ACCENT_SOFT, Theme.ACCENT_TEXT));
            }
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(10, 12, 10, 12));
            row.setBackground(Theme.fill(unread ? Theme.BG : Theme.SURFACE, Theme.RADIUS_M));
            dialog.addContent(row);
        }
        Button close = Ui.ghost("Close", null, dialog::close);
        Button markRead = Ui.primary("Mark all as read", "check", () -> {
            notifications.markAllRead();
            updateBell();
            dialog.close();
        });
        markRead.setDisable(notifications.unreadCount() == 0);
        dialog.addButtons(close, markRead);
        dialog.show();
    }

    private Window window() {
        return getScene().getWindow();
    }
}
