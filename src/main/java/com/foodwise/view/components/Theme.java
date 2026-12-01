package com.foodwise.view.components;

import com.foodwise.entity.Urgency;
import javafx.geometry.Insets;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * The design system in plain Java: every colour, font size, radius and spacing the screens use.
 * No CSS files: components get their look from these constants through the JavaFX API.
 */
public final class Theme {

    private Theme() {
    }

    // Surfaces and text
    public static final Color BG = Color.web("#f4efe8");
    public static final Color SURFACE = Color.WHITE;
    public static final Color SURFACE_2 = Color.web("#ebe4da");
    public static final Color INK = Color.web("#1f1d1b");
    public static final Color INK_2 = Color.web("#625b53");
    public static final Color LINE = Color.web("#e6dfd5");
    public static final Color DARK = Color.web("#262422");
    public static final Color ON_DARK = Color.web("#f4efe8");
    public static final Color ON_DARK_2 = Color.web("#f4efe8", 0.7);

    // Brand accent
    public static final Color ACCENT = Color.web("#f2945e");
    public static final Color ACCENT_SOFT = Color.web("#fde4d4");
    public static final Color ACCENT_TEXT = Color.web("#a8481a");

    // Errors (same family as "Expired")
    public static final Color DANGER = Color.web("#d33b3b");
    public static final Color DANGER_TEXT = Color.web("#9b1c1c");

    // Charts: one hue per meaning, used the same way on every chart
    public static final Color CHART_WASTED = Color.web("#d9692e");
    public static final Color CHART_CONSUMED = Color.web("#2f72b8");

    // Shape and spacing
    public static final double RADIUS_XL = 28;
    public static final double RADIUS_L = 22;
    public static final double RADIUS_M = 16;
    public static final double RADIUS_S = 12;
    public static final double PILL = 999;
    /** Minimum size of anything clickable. */
    public static final double TOUCH = 44;

    // Type scale
    public static final double TEXT_XS = 12;
    public static final double TEXT_S = 13;
    public static final double TEXT_M = 15;
    public static final double TEXT_L = 18;
    public static final double TEXT_XL = 24;
    public static final double TEXT_XXL = 32;

    /** The operating system's UI font (Segoe UI on Windows), so no font file is needed offline. */
    private static final String FAMILY = Font.getDefault().getFamily();

    public static Font font(double size) {
        return Font.font(FAMILY, FontWeight.NORMAL, size);
    }

    public static Font font(FontWeight weight, double size) {
        return Font.font(FAMILY, weight, size);
    }

    public static Background fill(Color color, double radius) {
        return new Background(new BackgroundFill(color, new CornerRadii(radius), Insets.EMPTY));
    }

    public static Border border(Color color, double radius, double width) {
        return new Border(new BorderStroke(color, BorderStrokeStyle.SOLID, new CornerRadii(radius), new BorderWidths(width)));
    }

    /** Soft shadow under cards. */
    public static DropShadow shadow() {
        return new DropShadow(18, 0, 6, Color.rgb(60, 40, 20, 0.08));
    }

    /** Strong colour of an urgency level (dots, bars). */
    public static Color color(Urgency urgency) {
        return switch (urgency) {
            case EXPIRED -> Color.web("#d33b3b");
            case USE_TODAY -> Color.web("#ec7a1c");
            case USE_SOON -> Color.web("#e3b100");
            case FRESH -> Color.web("#3e9b5f");
        };
    }

    /** Pale background of an urgency badge. */
    public static Color softColor(Urgency urgency) {
        return switch (urgency) {
            case EXPIRED -> Color.web("#fde3e1");
            case USE_TODAY -> Color.web("#fde6d0");
            case USE_SOON -> Color.web("#fdf1c3");
            case FRESH -> Color.web("#dcf1e3");
        };
    }

    /** Readable text colour on {@link #softColor} (contrast above 4.5:1). */
    public static Color textColor(Urgency urgency) {
        return switch (urgency) {
            case EXPIRED -> Color.web("#9b1c1c");
            case USE_TODAY -> Color.web("#94420b");
            case USE_SOON -> Color.web("#6e5400");
            case FRESH -> Color.web("#1d6b3a");
        };
    }
}
