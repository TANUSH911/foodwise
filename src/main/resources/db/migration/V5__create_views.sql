-- =====================================================================
-- Read-only views for reports. CURRENT_DATE is evaluated when the view is
-- queried, so urgency is always up to date. Date maths uses
-- "CURRENT_DATE + INTERVAL '3' DAY", which works on MySQL and H2.
-- =====================================================================

-- Active pantry with category label and urgency (same rules as Urgency.java).
CREATE VIEW v_pantry_status AS
SELECT f.id,
       f.name,
       c.label AS category,
       f.quantity,
       f.unit,
       f.price,
       f.expiry_date,
       CASE
           WHEN f.expiry_date < CURRENT_DATE                     THEN 'Expired'
           WHEN f.expiry_date = CURRENT_DATE                     THEN 'Use today'
           WHEN f.expiry_date <= CURRENT_DATE + INTERVAL '3' DAY THEN 'Use soon'
           ELSE 'Fresh'
       END AS urgency
FROM food_item f
JOIN category c ON c.code = f.category
WHERE f.status = 'ACTIVE';

-- Items and money wasted per calendar month (used by the Stats page).
CREATE VIEW v_monthly_waste AS
SELECT YEAR(status_date)  AS waste_year,
       MONTH(status_date) AS waste_month,
       COUNT(*)           AS items_wasted,
       SUM(price)         AS money_wasted
FROM food_item
WHERE status = 'WASTED'
GROUP BY YEAR(status_date), MONTH(status_date);

-- How often each recipe was cooked (LEFT JOIN keeps never-cooked recipes).
CREATE VIEW v_recipe_popularity AS
SELECT r.id          AS recipe_id,
       r.name        AS recipe,
       COUNT(cl.id)  AS times_cooked,
       MAX(cl.cooked_on) AS last_cooked
FROM recipe r
LEFT JOIN cook_log cl ON cl.recipe_id = r.id
GROUP BY r.id, r.name;
