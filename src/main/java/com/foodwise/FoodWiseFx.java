package com.foodwise;

import com.foodwise.entity.AppUser;
import com.foodwise.service.AuthService;
import com.foodwise.view.LoginView;
import com.foodwise.view.MainLayout;
import com.foodwise.view.TrayNotifier;
import com.foodwise.view.components.Icons;
import com.foodwise.view.components.Theme;
import com.foodwise.view.components.Ui;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.awt.image.BufferedImage;

/**
 * The desktop window. Shows a loading screen, starts Spring (database, services, scheduler)
 * on a background thread, then shows the sign-in screen. Closing the window keeps FoodWise
 * in the system tray so the 8 AM expiry check can still notify; "Quit" in the tray menu exits.
 */
public class FoodWiseFx extends Application {

    private ConfigurableApplicationContext context;
    private Stage stage;
    private boolean toldAboutTray;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("FoodWise");
        stage.getIcons().addAll(appIcon(256), appIcon(64), appIcon(32));

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        Scene scene = new Scene(loading(), Math.min(1280, screen.getWidth() * 0.92), Math.min(860, screen.getHeight() * 0.92));
        stage.setMinWidth(Math.min(900, screen.getWidth()));
        stage.setMinHeight(Math.min(600, screen.getHeight()));
        stage.setScene(scene);
        stage.show();

        String[] args = getParameters().getRaw().toArray(String[]::new);
        Thread startup = new Thread(() -> {
            try {
                // headless(false): Spring would otherwise switch AWT to headless mode and the tray would be off.
                ConfigurableApplicationContext started = new SpringApplicationBuilder(FoodWiseApplication.class)
                        .headless(false)
                        .run(args);
                Platform.runLater(() -> ready(started));
            } catch (Throwable e) {
                Platform.runLater(() -> failed(e));
            }
        }, "foodwise-startup");
        startup.setDaemon(true);
        startup.start();
    }

    private void ready(ConfigurableApplicationContext started) {
        context = started;
        TrayNotifier tray = context.getBean(TrayNotifier.class);
        boolean inTray = tray.install(toAwt(appIcon(64)),
                () -> Platform.runLater(this::bringToFront),
                () -> Platform.runLater(Platform::exit));
        if (inTray) {
            Platform.setImplicitExit(false); // keep running (and notifying) with the window closed
            stage.setOnCloseRequest(e -> {
                if (!toldAboutTray) {
                    toldAboutTray = true;
                    tray.notify("FoodWise is still running",
                            "It will keep checking expiry dates. Use the tray icon to open it again or quit.");
                }
            });
        }
        showLogin();
    }

    private void showLogin() {
        stage.getScene().setRoot(new LoginView(context.getBean(AuthService.class), this::showMain));
    }

    private void showMain(AppUser user) {
        MainLayout layout = context.getBean(MainLayout.class);
        stage.getScene().setRoot(layout);
        layout.open(user, this::showLogin);
    }

    private void bringToFront() {
        stage.show();
        stage.setIconified(false);
        stage.toFront();
    }

    private StackPane loading() {
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setMaxSize(36, 36);
        VBox box = new VBox(18, Ui.avatar(Icons.get("leaf", 30, Theme.INK), 64, Theme.ACCENT),
                Ui.text("Getting your kitchen ready…", Theme.TEXT_L, FontWeight.BOLD, Theme.INK), spinner);
        box.setAlignment(Pos.CENTER);
        StackPane root = new StackPane(box);
        root.setBackground(Theme.fill(Theme.BG, 0));
        return root;
    }

    private void failed(Throwable error) {
        Throwable cause = error;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        var message = Ui.muted("Is FoodWise already open in another window? Only one copy can use the database at a time.\n\n"
                + "Details: " + cause.getMessage());
        message.setTextAlignment(TextAlignment.CENTER);
        message.setMaxWidth(520);
        VBox box = new VBox(14, Ui.text("FoodWise couldn't start", Theme.TEXT_XL, FontWeight.BOLD, Theme.INK),
                message, Ui.primary("Close", null, Platform::exit));
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(32));
        StackPane root = new StackPane(box);
        root.setBackground(Theme.fill(Theme.BG, 0));
        stage.getScene().setRoot(root);
        error.printStackTrace();
    }

    @Override
    public void stop() {
        if (context != null) {
            context.close(); // also removes the tray icon
        }
        System.exit(0); // AWT's tray thread would otherwise keep the JVM alive
    }

    /** The leaf logo on an accent tile, drawn from the same icon set as the UI. */
    private static Image appIcon(double size) {
        StackPane tile = new StackPane(Icons.get("leaf", size * 0.6, Theme.INK));
        tile.setBackground(Theme.fill(Theme.ACCENT, size * 0.26));
        tile.setPrefSize(size, size);
        new Scene(tile, size, size, Color.TRANSPARENT);
        tile.applyCss();
        tile.layout();
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return tile.snapshot(params, null);
    }

    /** Copies a JavaFX image into an AWT image for the tray icon (no extra JavaFX-Swing module needed). */
    private static BufferedImage toAwt(Image image) {
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        PixelReader pixels = image.getPixelReader();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                out.setRGB(x, y, pixels.getArgb(x, y));
            }
        }
        return out;
    }
}
