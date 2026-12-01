-- =====================================================================
-- The desktop app works offline, so recipe photos are now bundled in the
-- app (src/main/resources/images/recipes) instead of loaded from the web.
-- image_url now holds that classpath location. Photos: TheMealDB.
-- =====================================================================

UPDATE recipe SET image_url = CONCAT('images/recipes/', LOWER(REPLACE(name, ' ', '-')), '.jpg');
