-- =====================================================================
-- FoodWise: SQL queries for data analysis (DBMS report, section 3.3).
-- Runs on H2 (MySQL mode) and MySQL 8. Try them in the H2 console:
-- http://localhost:8080/h2-console  (JDBC URL jdbc:h2:file:./data/foodwise;MODE=MySQL, user sa)
-- Ingredient matching here uses LIKE; the app's IngredientMatcher is stricter
-- (whole words, plurals), so counts can differ slightly from the Recipes page.
-- =====================================================================

-- Q1 (JOIN, ORDER BY): What is in the pantry right now, which category is each
-- item in, and which should be used first?
SELECT f.name, c.label AS category, f.quantity, f.unit, f.expiry_date
FROM food_item f
JOIN category c ON c.code = f.category
WHERE f.status = 'ACTIVE'
ORDER BY f.expiry_date, f.name;

-- Q2 (VIEW): Which items are expired or must be used within 3 days?
SELECT name, category, expiry_date, urgency
FROM v_pantry_status
WHERE urgency <> 'Fresh'
ORDER BY expiry_date, name;

-- Q3 (GROUP BY, HAVING, JOIN): In which categories was more than one item
-- thrown away, and how much money was lost in each?
SELECT c.label AS category, COUNT(*) AS items_wasted, SUM(f.price) AS money_lost
FROM food_item f
JOIN category c ON c.code = f.category
WHERE f.status = 'WASTED'
GROUP BY c.label
HAVING COUNT(*) > 1
ORDER BY items_wasted DESC, money_lost DESC;

-- Q4 (COUNT, SUM, AVG, MIN, MAX): How do eaten and wasted items compare in
-- number and price?
SELECT status,
       COUNT(*)             AS items,
       SUM(price)           AS total_value,
       ROUND(AVG(price), 2) AS avg_price,
       MIN(price)           AS cheapest,
       MAX(price)           AS costliest
FROM food_item
WHERE status <> 'ACTIVE'
GROUP BY status;

-- Q5 (VIEW): How many items and how much money were wasted each month?
SELECT waste_year, waste_month, items_wasted, money_wasted
FROM v_monthly_waste
ORDER BY waste_year, waste_month;

-- Q6 (NESTED QUERY): Which wasted items cost more than the average wasted item?
SELECT name, price, status_date
FROM food_item
WHERE status = 'WASTED'
  AND price > (SELECT AVG(price) FROM food_item WHERE status = 'WASTED')
ORDER BY price DESC;

-- Q7 (NESTED QUERY with IN, VIEW): Which recipes use at least one ingredient
-- that expires today or within 3 days?
SELECT r.name, r.prep_minutes, r.difficulty
FROM recipe r
WHERE r.id IN (SELECT ri.recipe_id
               FROM recipe_ingredient ri
               JOIN v_pantry_status p ON LOWER(p.name) LIKE CONCAT('%', ri.ingredient_name, '%')
               WHERE p.urgency IN ('Use today', 'Use soon'))
ORDER BY r.name;

-- Q8 (LEFT JOIN, GROUP BY): For every recipe, how many of its ingredients are
-- available in the pantry (not expired)?
SELECT r.name,
       COUNT(DISTINCT ri.ingredient_name) AS ingredients,
       COUNT(DISTINCT CASE WHEN p.id IS NOT NULL THEN ri.ingredient_name END) AS in_pantry
FROM recipe r
JOIN recipe_ingredient ri ON ri.recipe_id = r.id
LEFT JOIN v_pantry_status p ON LOWER(p.name) LIKE CONCAT('%', ri.ingredient_name, '%')
                           AND p.urgency <> 'Expired'
GROUP BY r.name
ORDER BY in_pantry DESC, ingredients, r.name;

-- Q9 (CORRELATED NOT EXISTS, relational division): Which recipes can be
-- cooked right now with nothing missing?
SELECT r.name
FROM recipe r
WHERE NOT EXISTS (
    SELECT 1
    FROM recipe_ingredient ri
    WHERE ri.recipe_id = r.id
      AND NOT EXISTS (SELECT 1
                      FROM v_pantry_status p
                      WHERE p.urgency <> 'Expired'
                        AND LOWER(p.name) LIKE CONCAT('%', ri.ingredient_name, '%')))
ORDER BY r.name;

-- Q10 (4-table JOIN, GROUP BY): What was cooked, when, and how much food
-- value did each meal save from the bin?
SELECT cl.cooked_on, r.name AS recipe,
       COUNT(cli.food_item_id) AS items_used,
       SUM(f.price)            AS value_saved
FROM cook_log cl
JOIN recipe r          ON r.id = cl.recipe_id
JOIN cook_log_item cli ON cli.cook_log_id = cl.id
JOIN food_item f       ON f.id = cli.food_item_id
GROUP BY cl.id, cl.cooked_on, r.name
ORDER BY cl.cooked_on;

-- Q11 (VIEW, HAVING-style filter): Which recipes were cooked more than once?
SELECT recipe, times_cooked, last_cooked
FROM v_recipe_popularity
WHERE times_cooked > 1
ORDER BY times_cooked DESC, recipe;

-- Q12 (JOIN, ORDER BY): Which expiry alerts are unread, and for which items?
SELECT n.message, f.name, f.expiry_date, n.created_at
FROM notification n
JOIN food_item f ON f.id = n.food_item_id
WHERE n.is_read = FALSE
ORDER BY f.expiry_date, f.name;
