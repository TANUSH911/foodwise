# FoodWise: Smart Food Expiry & Waste Predictor

FoodWise is a desktop app that tracks the food you buy, warns you before it expires, suggests
recipes that use the ingredients about to go bad, and shows how much food (and money) you waste
each month.

**100% Java:** JavaFX windows built entirely in Java code (no FXML, CSS or HTML), Spring Boot for
dependency injection, scheduling and transactions, and a SQL database (H2 by default, MySQL
optional) through JPA/Hibernate and Flyway. It runs **fully offline**: the database, recipe photos
and icons are all inside the app.

## Features

| Feature | Where in the app | Code |
|---|---|---|
| **Sign in** with one of four team accounts (passwords stored only as salted hashes) | First screen | `LoginView`, `AuthService`, `AppUser` |
| Add / edit / delete food items, mark **Eaten** or **Wasted**, with **Undo** | Pantry, `+` button | `FoodItemService`, `PantryView`, `ItemFormDialog` |
| Automatic urgency: Expired · Use today · Use soon (≤3 days) · Fresh | Colour-coded cards, filters | `Urgency` |
| Shelf-life defaults (category pre-fills expiry date) | Add-item form | `FoodCategory.defaultShelfDays` |
| Dashboard with freshness gauge and summary cards | Home | `DashboardView` |
| **Desktop notifications** for expiring food (at start-up, daily at 8 AM, and when you add food that expires soon) + bell with unread count | System tray, bell icon | `ExpiryCheckScheduler`, `NotificationService`, `TrayNotifier` |
| ⭐ **"Use these first"** ranking with a reason per item | Home | `PriorityService` |
| ⭐ **Smart recipes** ranked by soon-to-expire ingredients, "Missing: …", **Cook this** | Recipes | `RecipeService`, `IngredientMatcher` |
| Waste stats: per month, by category, eaten vs wasted, insight | Stats | `StatsService`, `StatsView` |

Closing the window keeps FoodWise running in the system tray so the 8 AM check can still notify
you. Double-click the tray icon to reopen it; use **Quit FoodWise** in the tray menu to exit.

## Sign in

| Username | Password |
|---|---|
| Bhavana · Pragnya · Paramathma · Tanush | shared with the team (not written here because this repository is public) |

Usernames are not case-sensitive; passwords are. All four accounts share one household pantry.

## Run it

**Needs:** JDK 21. Nothing else: Maven comes with the wrapper (`mvnw`) and the database is created
automatically.

```bash
git clone https://github.com/TANUSH911/foodwise.git
cd foodwise
./mvnw
```

On Windows use `mvnw.cmd`. In **IntelliJ IDEA**: *Open* the folder, let it import Maven, then run
`FoodWiseApplication` (IntelliJ can download JDK 21 for you under *File → Project Structure → SDKs*).

The first start takes a few minutes while dependencies download. Sample data (20 pantry items and
5 months of history) is added the first time.

| Task | Command |
|---|---|
| Run tests | `./mvnw test` |
| Build one runnable jar | `./mvnw -DskipTests package`, then `java -jar target/foodwise.jar` (the jar runs on Windows and Mac) |
| Run against MySQL | `./mvnw -Dspring-boot.run.profiles=mysql` (see [docs/DATABASE.md](docs/DATABASE.md)) |
| Reset local data | quit the app, delete the `.foodwise` folder in your home folder |

## Windows app (.exe, no Java needed on the demo PC)

On a Windows PC with JDK 21 installed, double-click **`build-windows.bat`** (or run it in a
terminal from the project folder). It builds the jar and packages it with `jpackage`:

```
dist\FoodWise\FoodWise.exe
```

The `dist\FoodWise` folder contains its own Java runtime, so you can copy it to any Windows PC
(for example on a USB stick) and run `FoodWise.exe` without installing anything. `jpackage`
can only build for the system it runs on, so build the Windows app on Windows.

## Project structure

```
src/main/java/com/foodwise
├── FoodWiseApplication.java   entry point (Spring configuration + launches JavaFX)
├── FoodWiseFx.java            JavaFX Application: window, start-up screen, login → main screen, tray
├── entity/       JPA entities mapped to SQL tables + enums (FoodCategory, ItemStatus, Urgency)
├── repository/   Spring Data repositories (SQL access) + query result records
├── service/      business logic: sign-in, pantry, priority ranking, recipes, alerts, stats
├── scheduler/    daily expiry check
├── config/       demo data seeder
└── view/         JavaFX screens: LoginView, MainLayout, Screen (abstract) and its
    │             subclasses DashboardView, PantryView, RecipesView, StatsView; TrayNotifier
    └── components/  Theme (colours, fonts), Ui (factory for buttons, cards, fields), Icons,
                     AppDialog and its subclasses, cards, Toasts

src/main/resources
├── application.properties         H2 settings (database file in ~/.foodwise)
├── application-mysql.properties   MySQL settings
├── db/migration/                  Flyway SQL V1-V7: schema, seeds, views, accounts, local photos
├── db/demo-data.sql               sample pantry rows (loaded once when empty)
├── icons/                         Lucide SVG icons (ISC licence), drawn as JavaFX shapes
└── images/recipes/                recipe photos (TheMealDB)

build-windows.bat               builds dist\FoodWise\FoodWise.exe
docs/DATABASE.md                schema, migrations, MySQL setup
docs/sql/report-queries.sql     analysis queries (joins, subqueries, views)
docs/report/                    DBMS micro-project report (.docx + .pdf)
docs/FoodWise_Project_Guide.pdf project guide, including the OOP concepts used
AGENTS.md                       conventions for contributors and AI coding tools
```

## OOP concepts in the code

| Concept | Where |
|---|---|
| **Abstraction** | `Screen` is an abstract class: every page has a header and must implement `refresh()` |
| **Inheritance** | `DashboardView`, `PantryView`, `RecipesView`, `StatsView` extend `Screen`; `ItemFormDialog`, `RecipeDetailDialog` extend `AppDialog`, which extends JavaFX `Stage` |
| **Polymorphism** | `MainLayout` holds the current page as a `Screen` / `Refreshable` and calls `refresh()` without knowing which page it is |
| **Interfaces** | `Refreshable`; Spring Data repositories are interfaces that Spring implements |
| **Encapsulation** | entities keep their fields private behind getters/setters; `AuthService` hides how passwords are hashed behind `login()` |
| **Enums with behaviour** | `Urgency.of(expiry, today)`, `Urgency.describe(daysLeft)`, `FoodCategory.defaultShelfDays`, `MainLayout.Page` |
| **Records** (immutable data) | `PriorityItem`, `RecipeMatch`, `WasteStats`, `FoodItemCard.Actions` |
| **Observer pattern** | `NotificationService` publishes an `ExpiryAlertEvent`; `TrayNotifier` listens and shows the notification |
| **Factory methods** | `Ui.primary(...)`, `Ui.card(...)`, `Icons.get(...)` build styled controls in one place |
| **Dependency injection** | services and `MainLayout` receive what they need through their constructors |

## How the unique feature works

1. Every active item gets an **urgency weight** from its days left:
   today = 10, tomorrow = 8, 2 days = 6, 3 days = 4, ≤7 days = 2, later = 1, expired = 0.
2. **Use these first** lists items by weight, with a reason such as *"Expires tomorrow · 1 L left"*.
3. Each recipe's score is the **sum of the weights of the pantry items it uses**
   (`IngredientMatcher` handles case and plurals: "Tomatoes" matches "tomato").
   Recipes that rescue the most soon-to-expire food come first.
4. **Cook this** marks the used items as eaten, which feeds straight into the waste stats.

## Team split

| Member | Owns |
|---|---|
| 1: Core / Data | `entity/`, `repository/`, `FoodItemService`, `db/migration/`, `Urgency`, `AuthService` |
| 2: UI | `FoodWiseFx`, `LoginView`, `MainLayout`, `DashboardView`, `PantryView`, `components/` |
| 3: Alerts + Stats | `NotificationService`, `ExpiryCheckScheduler`, `TrayNotifier`, `StatsService`, `StatsView` |
| 4: Recipes | `PriorityService`, `RecipeService`, `IngredientMatcher`, `RecipesView`, recipe seed SQL |

Workflow: one branch per person, small PRs, merge to `main` at least daily, and run `./mvnw test` before pushing.

## Demo script (~3 min)

1. **Sign in** as any team member. A toast and a desktop notification report the expiring food.
2. **Home**: the gauge, the summary cards and **Use these first** show the urgent items.
3. **+**: add "Milk", Dairy (expiry fills in automatically), set expiry to tomorrow. A heads-up toast
   and a desktop notification appear.
4. **Bell**: open the expiry alerts.
5. **Recipes**: the top picks use the expiring milk and tomatoes. Open one and check the *Missing* list.
6. **Cook this**: the ingredients are marked eaten (Undo is offered).
7. **Pantry**: mark an item **Wasted**.
8. **Stats**: the charts and the insight update.
9. Close the window: FoodWise keeps running in the tray. Quit it from the tray menu.

## Not included (by design)

Sign-up / per-user pantries, barcode scanning, email alerts and an ML predictor are out of scope.
The rule-based insight on the Stats page is the stand-in for the ML predictor.
