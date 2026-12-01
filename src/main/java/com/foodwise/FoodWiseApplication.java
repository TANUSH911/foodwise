package com.foodwise;

import javafx.application.Application;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point. Run with {@code ./mvnw} (or double-click the packaged app).
 * This class only holds the Spring configuration; the window is opened by {@link FoodWiseFx},
 * which starts Spring itself. Keeping {@code main} outside the JavaFX Application class lets
 * the app start from a plain fat jar without JavaFX module flags.
 */
@SpringBootApplication
@EnableScheduling
public class FoodWiseApplication {

    public static void main(String[] args) {
        Application.launch(FoodWiseFx.class, args);
    }
}
