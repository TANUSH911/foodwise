# Notes for contributors and AI coding assistants

Read this before changing code. It keeps the project consistent and the database clean.

## Stack
Java 21 · JavaFX 21 desktop UI (written in Java: no FXML, CSS or HTML) · Spring Boot 3.5 (non-web: DI, scheduling,
events) · Spring Data JPA / Hibernate · Flyway · H2 file database in `~/.foodwise` (default, offline) / MySQL (optional).
Run with `./mvnw`. Test with `./mvnw test`. Windows `.exe`: `build-windows.bat` (jpackage).

## Architecture rules
- Layers: `view` → `service` → `repository` → `entity`. Views never call repositories directly.
- Business rules go in `service/` as plain Java, and are unit-testable without Spring where possible
  (see `RecipeService.rank`, `PriorityService.eatFirst`, `IngredientMatcher`).
- Pass `LocalDate today` into logic instead of calling `LocalDate.now()` deep inside, so tests can pin the date.
- Records are used for read-only results (`PriorityItem`, `RecipeMatch`, `WasteStats`, `MonthlyWaste`).
- No Lombok; plain getters and setters.

## Database rules
- The schema is owned by Flyway SQL files in `src/main/resources/db/migration`. `ddl-auto=none`.
- **Never edit an existing `V*__*.sql` file.** Add a new `V<next>__<what>.sql`.
- SQL must run on both MySQL 8 and H2 in MySQL mode. Avoid engine-specific functions in migrations.
- Keep entities in sync with tables: snake_case columns ↔ camelCase fields (Spring's default naming).
- Enums are stored as strings (`@Enumerated(EnumType.STRING)`).
- Food items are not deleted when used: set `status` to CONSUMED/WASTED and `statusDate` (stats rely on it).
- More detail: `docs/DATABASE.md`.

## UI rules
- Every page is a subclass of the abstract `view/Screen` (which implements `Refreshable`), added to the
  `MainLayout.Page` enum. `MainLayout` creates it in `navigate(...)` and passes itself in as `shell`.
- JavaFX code runs on the FX thread. Slow work (sign-in, start-up) goes on a background thread and comes
  back with `Platform.runLater`. Spring beans are created on the start-up thread, not the FX thread.
- Styling is Java only: colours, radii and fonts are constants in `view/components/Theme.java`; build controls
  with the `Ui` factory methods (`Ui.primary`, `Ui.card`, `Ui.field`, ...) rather than styling them by hand.
  Do not add CSS files or raw colours in views.
- Dialogs extend `AppDialog` (a modal `Stage` with a scrolling body and a button row).
- Icons: `Ui.icon("name")` draws `src/main/resources/icons/<name>.svg` (Lucide) as JavaFX shapes. To add one,
  download it from https://lucide.dev and drop the SVG in that folder. Do not use emoji as icons.
- Accessibility: icon-only buttons use `Ui.iconButton(icon, label, action)` (sets accessible text and a tooltip);
  never show urgency by colour alone (badges include text); keep click targets ≥ 44px (`Theme.TOUCH`).
- Toasts: `shell.toasts().show(...)` / `.warning(...)` / `.undo(...)`. Desktop notifications: publish an
  `ExpiryAlertEvent` (see `NotificationService`); `TrayNotifier` shows it.

## Where to add common features
| Feature | Start here |
|---|---|
| Shopping list | new migration + entity `ShoppingItem`, `ShoppingService`, `ShoppingView`, nav link in `MainLayout` |
| Partial use (reduce quantity) | `FoodItemService` new method, button in `FoodItemCard` |
| Email alerts | add `spring-boot-starter-mail`, listen for `ExpiryAlertEvent` like `TrayNotifier` does |
| More recipes | new migration `V8__more_recipes.sql` (same pattern as `V2__seed_recipes.sql`) + photo in `images/recipes/` |
| Per-user pantries | `user_id` column on `food_item` (new migration), filter by `MainLayout.user()` in the services |
| New account | new migration inserting into `app_user`; get the hash from `AuthService.hash(...)` |
