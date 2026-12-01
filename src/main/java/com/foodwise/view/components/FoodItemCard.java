package com.foodwise.view.components;

import com.foodwise.entity.FoodItem;
import com.foodwise.entity.Urgency;
import com.foodwise.service.Formats;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.util.function.Consumer;

/** Pantry item card coloured by urgency, with Eaten / Wasted / Edit / Delete actions. */
public class FoodItemCard extends VBox {

    /** Callbacks for the card's buttons. */
    public record Actions(Consumer<FoodItem> consumed, Consumer<FoodItem> wasted,
                          Consumer<FoodItem> edit, Consumer<FoodItem> delete) {
    }

    public FoodItemCard(FoodItem item, LocalDate today, Actions actions) {
        super(14);
        Urgency urgency = item.urgency(today);
        String name = item.getName();

        VBox text = new VBox(2, Ui.text(name, Theme.TEXT_M, FontWeight.BOLD, Theme.INK),
                Ui.muted(Formats.quantity(item) + " · " + item.getCategory().getLabel()));
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox top = new HBox(12, Ui.avatar(Ui.categoryIcon(item.getCategory(), 20, Theme.textColor(urgency)), 44,
                Theme.softColor(urgency)), text, Ui.urgencyBadge(urgency));
        top.setAlignment(Pos.TOP_LEFT);

        HBox expiry = new HBox(6, Ui.icon("clock", 16, Theme.textColor(urgency)),
                Ui.text(Urgency.describe(item.daysLeft(today)), Theme.TEXT_S, FontWeight.BOLD, Theme.textColor(urgency)));
        expiry.setAlignment(Pos.CENTER_LEFT);

        HBox buttons = new HBox(4,
                withLabel(Ui.ghost("Eaten", "check", () -> actions.consumed().accept(item)), "Mark " + name + " as eaten"),
                withLabel(Ui.ghost("Wasted", "trash-2", () -> actions.wasted().accept(item)), "Mark " + name + " as wasted"),
                Ui.spacer(),
                Ui.iconButton("pencil", "Edit " + name, () -> actions.edit().accept(item)),
                Ui.iconButton("x", "Delete " + name, () -> actions.delete().accept(item)));
        buttons.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(top, expiry, buttons);
        setPadding(new javafx.geometry.Insets(18, 14, 10, 18));
        setBackground(Theme.fill(Theme.SURFACE, Theme.RADIUS_L));
        setBorder(Theme.border(urgency == Urgency.FRESH ? Theme.LINE : Theme.softColor(urgency), Theme.RADIUS_L, 2));
        setEffect(Theme.shadow());
    }

    private static javafx.scene.control.Button withLabel(javafx.scene.control.Button button, String label) {
        button.setAccessibleText(label);
        button.setTooltip(new javafx.scene.control.Tooltip(label));
        button.setPadding(new javafx.geometry.Insets(0, 12, 0, 10));
        return button;
    }
}
