-- =====================================================================
-- Demo data (DML). Loaded by DemoDataSeeder only when food_item is empty
-- and foodwise.demo-data=true. Not a Flyway migration, so a real database
-- never gets sample rows. Dates are relative to CURRENT_DATE so the demo
-- never goes stale. Recipes and categories are seeded by migrations V2/V3.
-- =====================================================================

-- Active pantry: 20 items (status defaults to ACTIVE)
INSERT INTO food_item (name, category, quantity, unit, price, purchase_date, expiry_date) VALUES
('Milk',               'DAIRY',      1,   'L',    68,  CURRENT_DATE - INTERVAL '3' DAY,  CURRENT_DATE + INTERVAL '1' DAY),
('Tomatoes',           'VEGETABLES', 6,   'pcs',  60,  CURRENT_DATE - INTERVAL '4' DAY,  CURRENT_DATE),
('Spinach',            'VEGETABLES', 250, 'g',    40,  CURRENT_DATE - INTERVAL '3' DAY,  CURRENT_DATE + INTERVAL '1' DAY),
('Paneer',             'DAIRY',      200, 'g',    95,  CURRENT_DATE - INTERVAL '2' DAY,  CURRENT_DATE + INTERVAL '2' DAY),
('Bananas',            'FRUITS',     4,   'pcs',  50,  CURRENT_DATE - INTERVAL '5' DAY,  CURRENT_DATE + INTERVAL '2' DAY),
('Chicken breast',     'MEAT',       500, 'g',    280, CURRENT_DATE - INTERVAL '1' DAY,  CURRENT_DATE + INTERVAL '1' DAY),
('Bread',              'BAKERY',     1,   'pack', 45,  CURRENT_DATE - INTERVAL '3' DAY,  CURRENT_DATE - INTERVAL '1' DAY),
('Yogurt',             'DAIRY',      400, 'g',    70,  CURRENT_DATE - INTERVAL '4' DAY,  CURRENT_DATE + INTERVAL '3' DAY),
('Eggs',               'DAIRY',      12,  'pcs',  84,  CURRENT_DATE - INTERVAL '5' DAY,  CURRENT_DATE + INTERVAL '9' DAY),
('Onions',             'VEGETABLES', 1,   'kg',   40,  CURRENT_DATE - INTERVAL '6' DAY,  CURRENT_DATE + INTERVAL '14' DAY),
('Potatoes',           'VEGETABLES', 2,   'kg',   70,  CURRENT_DATE - INTERVAL '6' DAY,  CURRENT_DATE + INTERVAL '20' DAY),
('Carrots',            'VEGETABLES', 500, 'g',    35,  CURRENT_DATE - INTERVAL '2' DAY,  CURRENT_DATE + INTERVAL '5' DAY),
('Capsicum',           'VEGETABLES', 2,   'pcs',  30,  CURRENT_DATE - INTERVAL '2' DAY,  CURRENT_DATE + INTERVAL '4' DAY),
('Cream',              'DAIRY',      200, 'ml',   65,  CURRENT_DATE - INTERVAL '2' DAY,  CURRENT_DATE + INTERVAL '6' DAY),
('Butter',             'DAIRY',      100, 'g',    56,  CURRENT_DATE - INTERVAL '10' DAY, CURRENT_DATE + INTERVAL '30' DAY),
('Cheese slices',      'DAIRY',      10,  'pcs',  120, CURRENT_DATE - INTERVAL '7' DAY,  CURRENT_DATE + INTERVAL '12' DAY),
('Green peas',         'FROZEN',     500, 'g',    90,  CURRENT_DATE - INTERVAL '12' DAY, CURRENT_DATE + INTERVAL '120' DAY),
('Basmati rice',       'GRAINS',     5,   'kg',   650, CURRENT_DATE - INTERVAL '30' DAY, CURRENT_DATE + INTERVAL '300' DAY),
('Lentils (toor dal)', 'GRAINS',     1,   'kg',   160, CURRENT_DATE - INTERVAL '20' DAY, CURRENT_DATE + INTERVAL '200' DAY),
('Garlic',             'VEGETABLES', 100, 'g',    30,  CURRENT_DATE - INTERVAL '8' DAY,  CURRENT_DATE + INTERVAL '10' DAY);

-- History for the stats: 26 items eaten (CONSUMED) or thrown away (WASTED) over the last 5 months
INSERT INTO food_item (name, category, quantity, unit, price, purchase_date, expiry_date, status, status_date) VALUES
('Milk',      'DAIRY',      1, 'pcs', 68,  CURRENT_DATE - INTERVAL '5' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '5' MONTH, 'WASTED',   CURRENT_DATE - INTERVAL '5' MONTH),
('Bread',     'BAKERY',     1, 'pcs', 45,  CURRENT_DATE - INTERVAL '5' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '5' MONTH, 'WASTED',   CURRENT_DATE - INTERVAL '5' MONTH),
('Rice',      'GRAINS',     1, 'pcs', 120, CURRENT_DATE - INTERVAL '5' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '5' MONTH, 'CONSUMED', CURRENT_DATE - INTERVAL '5' MONTH),
('Yogurt',    'DAIRY',      1, 'pcs', 70,  CURRENT_DATE - INTERVAL '4' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '4' MONTH, 'WASTED',   CURRENT_DATE - INTERVAL '4' MONTH),
('Spinach',   'VEGETABLES', 1, 'pcs', 40,  CURRENT_DATE - INTERVAL '4' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '4' MONTH, 'WASTED',   CURRENT_DATE - INTERVAL '4' MONTH),
('Paneer',    'DAIRY',      1, 'pcs', 95,  CURRENT_DATE - INTERVAL '4' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '4' MONTH, 'WASTED',   CURRENT_DATE - INTERVAL '4' MONTH),
('Apples',    'FRUITS',     1, 'pcs', 120, CURRENT_DATE - INTERVAL '4' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '4' MONTH, 'CONSUMED', CURRENT_DATE - INTERVAL '4' MONTH),
('Eggs',      'DAIRY',      1, 'pcs', 84,  CURRENT_DATE - INTERVAL '4' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '4' MONTH, 'CONSUMED', CURRENT_DATE - INTERVAL '4' MONTH),
('Milk',      'DAIRY',      1, 'pcs', 68,  CURRENT_DATE - INTERVAL '3' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '3' MONTH, 'WASTED',   CURRENT_DATE - INTERVAL '3' MONTH),
('Bananas',   'FRUITS',     1, 'pcs', 50,  CURRENT_DATE - INTERVAL '3' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '3' MONTH, 'WASTED',   CURRENT_DATE - INTERVAL '3' MONTH),
('Tomatoes',  'VEGETABLES', 1, 'pcs', 60,  CURRENT_DATE - INTERVAL '3' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '3' MONTH, 'CONSUMED', CURRENT_DATE - INTERVAL '3' MONTH),
('Chicken',   'MEAT',       1, 'pcs', 280, CURRENT_DATE - INTERVAL '3' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '3' MONTH, 'CONSUMED', CURRENT_DATE - INTERVAL '3' MONTH),
('Onions',    'VEGETABLES', 1, 'pcs', 40,  CURRENT_DATE - INTERVAL '3' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '3' MONTH, 'CONSUMED', CURRENT_DATE - INTERVAL '3' MONTH),
('Cream',     'DAIRY',      1, 'pcs', 65,  CURRENT_DATE - INTERVAL '2' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '2' MONTH, 'WASTED',   CURRENT_DATE - INTERVAL '2' MONTH),
('Coriander', 'VEGETABLES', 1, 'pcs', 15,  CURRENT_DATE - INTERVAL '2' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '2' MONTH, 'WASTED',   CURRENT_DATE - INTERVAL '2' MONTH),
('Bread',     'BAKERY',     1, 'pcs', 45,  CURRENT_DATE - INTERVAL '2' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '2' MONTH, 'CONSUMED', CURRENT_DATE - INTERVAL '2' MONTH),
('Milk',      'DAIRY',      1, 'pcs', 68,  CURRENT_DATE - INTERVAL '2' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '2' MONTH, 'CONSUMED', CURRENT_DATE - INTERVAL '2' MONTH),
('Carrots',   'VEGETABLES', 1, 'pcs', 35,  CURRENT_DATE - INTERVAL '2' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '2' MONTH, 'CONSUMED', CURRENT_DATE - INTERVAL '2' MONTH),
('Yogurt',    'DAIRY',      1, 'pcs', 70,  CURRENT_DATE - INTERVAL '1' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '1' MONTH, 'WASTED',   CURRENT_DATE - INTERVAL '1' MONTH),
('Mangoes',   'FRUITS',     1, 'pcs', 200, CURRENT_DATE - INTERVAL '1' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '1' MONTH, 'CONSUMED', CURRENT_DATE - INTERVAL '1' MONTH),
('Eggs',      'DAIRY',      1, 'pcs', 84,  CURRENT_DATE - INTERVAL '1' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '1' MONTH, 'CONSUMED', CURRENT_DATE - INTERVAL '1' MONTH),
('Potatoes',  'VEGETABLES', 1, 'pcs', 70,  CURRENT_DATE - INTERVAL '1' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '1' MONTH, 'CONSUMED', CURRENT_DATE - INTERVAL '1' MONTH),
('Fish',      'MEAT',       1, 'pcs', 350, CURRENT_DATE - INTERVAL '1' MONTH - INTERVAL '6' DAY, CURRENT_DATE - INTERVAL '1' MONTH, 'CONSUMED', CURRENT_DATE - INTERVAL '1' MONTH),
('Lettuce',   'VEGETABLES', 1, 'pcs', 60,  CURRENT_DATE - INTERVAL '6' DAY,                      CURRENT_DATE,                      'WASTED',   CURRENT_DATE),
('Milk',      'DAIRY',      1, 'pcs', 68,  CURRENT_DATE - INTERVAL '6' DAY,                      CURRENT_DATE,                      'CONSUMED', CURRENT_DATE),
('Cheese',    'DAIRY',      1, 'pcs', 120, CURRENT_DATE - INTERVAL '6' DAY,                      CURRENT_DATE,                      'CONSUMED', CURRENT_DATE);

-- Past meals: INSERT ... SELECT looks up each recipe id by name
INSERT INTO cook_log (recipe_id, cooked_on)
SELECT r.id, m.cooked_on
FROM recipe r
JOIN (
              SELECT 'Fluffy Pancakes' AS recipe_name, CURRENT_DATE - INTERVAL '4' MONTH AS cooked_on
    UNION ALL SELECT 'Chicken and Potato Curry', CURRENT_DATE - INTERVAL '3' MONTH
    UNION ALL SELECT 'Carrot Soup',              CURRENT_DATE - INTERVAL '2' MONTH
    UNION ALL SELECT 'Fluffy Pancakes',          CURRENT_DATE - INTERVAL '2' MONTH
    UNION ALL SELECT 'Spanish Tortilla',         CURRENT_DATE - INTERVAL '1' MONTH
) m ON m.recipe_name = r.name;

-- Which consumed items each meal used: matched by recipe, item name and date
INSERT INTO cook_log_item (cook_log_id, food_item_id)
SELECT cl.id, f.id
FROM cook_log cl
JOIN recipe r ON r.id = cl.recipe_id
JOIN (
              SELECT 'Fluffy Pancakes' AS recipe_name, 'Eggs' AS item_name
    UNION ALL SELECT 'Fluffy Pancakes',          'Milk'
    UNION ALL SELECT 'Chicken and Potato Curry', 'Chicken'
    UNION ALL SELECT 'Chicken and Potato Curry', 'Tomatoes'
    UNION ALL SELECT 'Chicken and Potato Curry', 'Onions'
    UNION ALL SELECT 'Carrot Soup',              'Carrots'
    UNION ALL SELECT 'Spanish Tortilla',         'Eggs'
    UNION ALL SELECT 'Spanish Tortilla',         'Potatoes'
) u ON u.recipe_name = r.name
JOIN food_item f ON f.name = u.item_name
                AND f.status = 'CONSUMED'
                AND f.status_date = cl.cooked_on;
