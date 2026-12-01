# Database guide

FoodWise uses a **SQL** database. The same SQL runs on two engines:

| Engine | When | How to use |
|---|---|---|
| **H2** (file `~/.foodwise/foodwise.mv.db`, MySQL mode) | Default: offline, nothing to install | Just start the app |
| **MySQL 8** | Final demo / production | `./mvnw -Dspring-boot.run.profiles=mysql` |

## Who owns the schema

**Flyway** creates and changes tables from the SQL files in
`src/main/resources/db/migration`. Hibernate is set to `ddl-auto=none`, so it
never touches tables on its own. That keeps the schema readable and identical
on every laptop.

| File | What it does |
|---|---|
| `V1__create_schema.sql` | Creates `food_item`, `recipe`, `recipe_ingredient`, `notification` with keys, checks and indexes |
| `V2__seed_recipes.sql` | Inserts the 12 recipes and their 54 ingredients |
| `V3__add_category_table.sql` | Adds `category` (label, default shelf days) and the FK from `food_item.category` |
| `V4__add_cook_log.sql` | Adds `cook_log` and `cook_log_item` (which items each cooked meal used) |
| `V5__create_views.sql` | Creates the views `v_pantry_status`, `v_monthly_waste`, `v_recipe_popularity` |
| `V6__add_app_user.sql` | Adds `app_user` (the four sign-in accounts, passwords stored only as salted PBKDF2 hashes) |
| `V7__local_recipe_images.sql` | Points `recipe.image_url` at photos bundled in the app, so it works offline |

Demo pantry data (20 items, 26 history rows, 5 past meals) is plain SQL in
`src/main/resources/db/demo-data.sql`. It is **not** a migration: `DemoDataSeeder.java`
runs it only when `food_item` is empty. Dates are relative to `CURRENT_DATE`, so the
demo never goes stale. Switch it off with `foodwise.demo-data=false`.

## Tables

```
category ─────< food_item ─────────────< notification          recipe ─────< recipe_ingredient
  code (PK)       id (PK)                  id (PK)                 id (PK)       recipe_id (PK, FK)
  label (UQ)      name                     food_item_id (FK, UQ)   name (UQ)     ingredient_name (PK)
  default_        category (FK)            message                 cuisine       amount
  shelf_days      quantity, unit           created_at              prep_minutes
                  price (nullable)         is_read                 servings
                  purchase_date                                    difficulty
                  expiry_date                                      image_url
                  status  ACTIVE|CONSUMED|WASTED                   instructions
                  status_date                                        │
                       │                                             │
                       └──< cook_log_item >── cook_log >─────────────┘
                            cook_log_id (PK, FK)   id (PK)
                            food_item_id (PK, FK)  recipe_id (FK)
                                                   cooked_on
```

`app_user` (id PK, username UQ, display_name, password_hash, created_at) stands alone: every
account shares one household pantry, so no other table points to it.

Diagrams: [ER diagram](diagrams/er-diagram.png), [schema diagram](diagrams/schema-diagram.png).

Rules worth knowing:

- Items are **never deleted** when eaten or thrown away. `status` changes and
  `status_date` records the day. Waste statistics depend on this history.
- `food_item.category` stores the Java enum name (`DAIRY`, `VEGETABLES`, ...) and is a
  foreign key to `category.code`. Keep the `category` rows in sync with `FoodCategory.java`
  (a test checks this).
- Urgency (Expired / Use today / Use soon / Fresh) is **computed** from
  `expiry_date`, not stored. See `Urgency.java` and the view `v_pantry_status`.
- "Cook this" marks the used items CONSUMED and writes one `cook_log` row plus its
  `cook_log_item` rows in one transaction (`RecipeService.cook`); Undo reverses both.
- Deleting a food item deletes its notification (`ON DELETE CASCADE`).
- CHECK constraints stop bad data: quantity > 0, price >= 0, expiry >= purchase.

## Changing the schema (important)

1. **Never edit a migration that already ran.** Flyway checksums them and the app will refuse to start.
2. Add a new file with the next number, e.g. `V8__add_shopping_list.sql`.
3. Write SQL that works on both MySQL and H2 (stick to `VARCHAR`, `INT`,
   `BIGINT`, `DECIMAL`, `DATE`, `TIMESTAMP`, `BOOLEAN`, `AUTO_INCREMENT`).
4. Update the matching `@Entity` class so its fields match the new columns.
5. Run `./mvnw test`. `FoodWiseApplicationTest` boots the app on a fresh database.

If your local H2 database gets into a bad state, quit the app and delete the `.foodwise` folder in your
home folder (`C:\Users\<you>\.foodwise` on Windows). It is recreated, with fresh demo data, on the next start.

## Looking at the data

- **H2:** quit FoodWise first (H2 locks the file while the app runs), then open it in IntelliJ's *Database*
  tool window or with H2's own shell:
  `java -cp ~/.m2/repository/com/h2database/h2/2.3.232/h2-2.3.232.jar org.h2.tools.Shell -url "jdbc:h2:file:~/.foodwise/foodwise;MODE=MySQL" -user sa`
  (empty password).
- **MySQL:** any client (MySQL Workbench, DBeaver, `mysql` CLI).

Example: monthly waste, straight from the view (the Stats page reads it in `FoodItemRepository.monthlyWaste`):

```sql
SELECT waste_year, waste_month, items_wasted, money_wasted
FROM v_monthly_waste
ORDER BY waste_year, waste_month;
```

More analysis queries (joins, subqueries, GROUP BY/HAVING, views) with their questions are in
[sql/report-queries.sql](sql/report-queries.sql). H2 has no `DESC t`; use `SHOW COLUMNS FROM t` (works on MySQL too).

## MySQL setup (once)

```sql
CREATE DATABASE foodwise CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Credentials are read from environment variables, so they are never committed:

```bash
export DB_USER=root DB_PASSWORD=yourpassword   # optional: DB_HOST, DB_PORT
./mvnw -Dspring-boot.run.profiles=mysql
```

Flyway creates the tables on first start.
