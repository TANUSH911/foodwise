package com.foodwise;

import com.foodwise.entity.FoodCategory;
import com.foodwise.entity.ItemStatus;
import com.foodwise.repository.CookLogRepository;
import com.foodwise.repository.FoodItemRepository;
import com.foodwise.repository.RecipeRepository;
import com.foodwise.service.AuthService;
import com.foodwise.service.ExpiryAlertEvent;
import com.foodwise.service.FoodItemService;
import com.foodwise.service.NotificationService;
import com.foodwise.service.RecipeMatch;
import com.foodwise.service.RecipeService;
import com.foodwise.service.StatsService;
import com.foodwise.service.WasteStats;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Boots the app on an in-memory H2 database: runs the Flyway migrations, demo seeder and SQL queries. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:foodwise-test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "foodwise.alerts.cron=-"
})
@RecordApplicationEvents
class FoodWiseApplicationTest {

    @Autowired FoodItemRepository foodItems;
    @Autowired RecipeRepository recipes;
    @Autowired NotificationService notifications;
    @Autowired RecipeService recipeService;
    @Autowired StatsService stats;
    @Autowired CookLogRepository cookLogs;
    @Autowired JdbcTemplate jdbc;
    @Autowired AuthService auth;
    @Autowired FoodItemService foodItemService;
    @Autowired ApplicationEvents events;

    @Test
    void schemaSeedAndQueriesWork() {
        assertEquals(12, recipes.count());
        assertEquals(20, foodItems.countByStatus(ItemStatus.ACTIVE));
        assertTrue(notifications.unreadCount() > 0, "startup expiry check should create alerts");

        WasteStats waste = stats.wasteStats(LocalDate.now());
        assertEquals(StatsService.MONTHS, waste.monthly().size());
        // all demo waste is inside the 6-month window, so the view's months must add up to it
        assertEquals(foodItems.countByStatus(ItemStatus.WASTED),
                waste.monthly().stream().mapToLong(m -> m.items()).sum());
        assertFalse(waste.byCategory().isEmpty());
        assertEquals("DAIRY", waste.byCategory().get(0).category().name());

        assertTrue(recipeService.suggest(LocalDate.now()).get(0).score() > 0);
    }

    @Test
    void categoryTableMatchesEnum() {
        List<String> codes = jdbc.queryForList("SELECT code FROM category ORDER BY code", String.class);
        assertEquals(Arrays.stream(FoodCategory.values()).map(Enum::name).sorted().toList(), codes);
        for (FoodCategory c : FoodCategory.values()) {
            assertEquals(c.getLabel(), jdbc.queryForObject("SELECT label FROM category WHERE code = ?", String.class, c.name()));
            assertEquals(c.getDefaultShelfDays(),
                    jdbc.queryForObject("SELECT default_shelf_days FROM category WHERE code = ?", Integer.class, c.name()));
        }
    }

    @Test
    void demoCookLogAndViewsWork() {
        assertEquals(5, jdbc.queryForObject("SELECT COUNT(*) FROM cook_log", Integer.class));
        assertEquals(8, jdbc.queryForObject("SELECT COUNT(*) FROM cook_log_item", Integer.class));
        assertEquals(20, jdbc.queryForObject("SELECT COUNT(*) FROM v_pantry_status", Integer.class));
        assertEquals("Expired", jdbc.queryForObject("SELECT urgency FROM v_pantry_status WHERE name = 'Bread'", String.class));
        assertEquals("Use today", jdbc.queryForObject("SELECT urgency FROM v_pantry_status WHERE name = 'Tomatoes'", String.class));
        assertEquals(2, jdbc.queryForObject(
                "SELECT times_cooked FROM v_recipe_popularity WHERE recipe = 'Fluffy Pancakes'", Integer.class));
    }

    @Test
    void cookAndUndoKeepTheLogInSync() {
        LocalDate today = LocalDate.now();
        RecipeMatch best = recipeService.suggest(today).get(0);
        long active = foodItems.countByStatus(ItemStatus.ACTIVE);
        long logs = cookLogs.count();

        var cooked = recipeService.cook(best, today);
        assertEquals(active - best.usedItems().size(), foodItems.countByStatus(ItemStatus.ACTIVE));
        assertEquals(best.usedItems().size(), jdbc.queryForObject(
                "SELECT COUNT(*) FROM cook_log_item WHERE cook_log_id = ?", Integer.class, cooked.getId()));

        recipeService.uncook(cooked);
        assertEquals(active, foodItems.countByStatus(ItemStatus.ACTIVE));
        assertEquals(logs, cookLogs.count());
    }

    @Test
    void teamAccountsSignInWithTheirOwnPasswordOnly() {
        // the fixed demo accounts from migration V6 (stored as PBKDF2 hashes)
        assertEquals("Bhavana", auth.login("Bhavana", "Bhavana_01").orElseThrow().getDisplayName());
        assertTrue(auth.login("pragnya", "Pragnya_02").isPresent(), "usernames ignore case");
        assertTrue(auth.login(" Paramathma ", "Paramathma_03").isPresent(), "spaces around the name are ignored");
        assertTrue(auth.login("Tanush", "Bhavana_04").isPresent());

        assertTrue(auth.login("Bhavana", "bhavana_01").isEmpty(), "passwords are case-sensitive");
        assertTrue(auth.login("Bhavana", "Pragnya_02").isEmpty(), "another user's password must not work");
        assertTrue(auth.login("nobody", "Bhavana_01").isEmpty());
        assertTrue(auth.login(null, null).isEmpty());
        assertFalse(jdbc.queryForList("SELECT password_hash FROM app_user", String.class).contains("Bhavana_01"),
                "only hashes are stored");
    }

    @Test
    void recipePhotosShipWithTheApp() {
        for (String path : jdbc.queryForList("SELECT image_url FROM recipe", String.class)) {
            assertNotNull(getClass().getResource("/" + path), "missing offline photo " + path);
        }
    }

    @Test
    @Transactional // rolled back afterwards, so the other tests still see the 20 demo items
    void addingFoodThatExpiresSoonRaisesADesktopAlert() {
        LocalDate today = LocalDate.now();
        foodItemService.save(new com.foodwise.entity.FoodItem("Test curd", FoodCategory.DAIRY, BigDecimal.ONE, "pcs",
                null, today, today.plusDays(1)));
        assertTrue(events.stream(ExpiryAlertEvent.class)
                .anyMatch(e -> e.messages().equals(List.of("Test curd: expires tomorrow"))));
    }
}
