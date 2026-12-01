-- =====================================================================
-- Cooking history. Each "Cook this" click adds one cook_log row, and
-- cook_log_item records which pantry items that meal used up.
-- recipe 1:N cook_log, and cook_log M:N food_item (through cook_log_item).
-- =====================================================================

CREATE TABLE cook_log (
    id        BIGINT NOT NULL AUTO_INCREMENT,
    recipe_id BIGINT NOT NULL,
    cooked_on DATE   NOT NULL,
    CONSTRAINT pk_cook_log PRIMARY KEY (id),
    CONSTRAINT fk_cook_log_recipe FOREIGN KEY (recipe_id)
        REFERENCES recipe (id) ON DELETE CASCADE
);

CREATE TABLE cook_log_item (
    cook_log_id  BIGINT NOT NULL,
    food_item_id BIGINT NOT NULL,
    CONSTRAINT pk_cook_log_item PRIMARY KEY (cook_log_id, food_item_id),
    CONSTRAINT fk_cook_log_item_log FOREIGN KEY (cook_log_id)
        REFERENCES cook_log (id) ON DELETE CASCADE,
    CONSTRAINT fk_cook_log_item_food FOREIGN KEY (food_item_id)
        REFERENCES food_item (id) ON DELETE CASCADE
);
