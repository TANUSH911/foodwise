package com.foodwise.view;

import com.foodwise.service.ExpiryAlertEvent;
import jakarta.annotation.PreDestroy;
import javafx.application.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.awt.AWTException;
import java.awt.Image;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.util.ArrayList;
import java.util.List;

/**
 * Desktop notifications through the operating system's tray (the Windows notification area).
 * Listens for {@link ExpiryAlertEvent}s from the service layer (observer pattern), so the
 * services never depend on the UI. Alerts that arrive before the tray icon exists
 * (the start-up check runs while the app is still loading) are shown once it is installed.
 */
@Component
public class TrayNotifier {

    private static final Logger log = LoggerFactory.getLogger(TrayNotifier.class);
    private static final int MAX_LINES = 3;

    private final List<String> pending = new ArrayList<>();
    private TrayIcon trayIcon;
    private volatile Runnable onAlert;

    /**
     * Puts the FoodWise icon in the tray with Open / Quit menu items.
     * Returns false when the system has no tray; the caller then quits when the window closes.
     */
    public synchronized boolean install(Image icon, Runnable onOpen, Runnable onQuit) {
        if (!SystemTray.isSupported()) {
            return false;
        }
        PopupMenu menu = new PopupMenu();
        MenuItem open = new MenuItem("Open FoodWise");
        open.addActionListener(e -> onOpen.run());
        MenuItem quit = new MenuItem("Quit FoodWise");
        quit.addActionListener(e -> onQuit.run());
        menu.add(open);
        menu.addSeparator();
        menu.add(quit);

        TrayIcon created = new TrayIcon(icon, "FoodWise", menu);
        created.setImageAutoSize(true);
        created.addActionListener(e -> onOpen.run()); // double-click on Windows
        try {
            SystemTray.getSystemTray().add(created);
        } catch (AWTException e) {
            log.warn("Could not add the tray icon; desktop notifications are off", e);
            return false;
        }
        trayIcon = created;
        if (!pending.isEmpty()) {
            showAlerts(pending);
            pending.clear();
        }
        return true;
    }

    /** Called on the JavaFX thread after each alert, e.g. to update the bell badge. Null to stop. */
    public void setOnAlert(Runnable onAlert) {
        this.onAlert = onAlert;
    }

    @EventListener
    public synchronized void onExpiryAlert(ExpiryAlertEvent event) {
        if (trayIcon == null) {
            pending.addAll(event.messages());
        } else {
            showAlerts(event.messages());
        }
        Runnable callback = onAlert;
        if (callback != null) {
            Platform.runLater(callback);
        }
    }

    /** A plain information notification, e.g. "still running in the tray". */
    public synchronized void notify(String title, String message) {
        if (trayIcon != null) {
            trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO);
        }
    }

    private void showAlerts(List<String> messages) {
        String title = messages.size() == 1 ? "Food expiring soon" : messages.size() + " foods expiring soon";
        List<String> lines = new ArrayList<>(messages.subList(0, Math.min(MAX_LINES, messages.size())));
        if (messages.size() > MAX_LINES) {
            lines.add("+ " + (messages.size() - MAX_LINES) + " more. Open FoodWise to see them all.");
        }
        trayIcon.displayMessage(title, String.join("\n", lines), TrayIcon.MessageType.WARNING);
    }

    @PreDestroy
    public synchronized void remove() {
        if (trayIcon != null) {
            SystemTray.getSystemTray().remove(trayIcon);
            trayIcon = null;
        }
    }
}
