-- =====================================================================
-- Food categories become a lookup table, so food_item.category is a real
-- foreign key (1:N) and the category facts (label, shelf life) are stored
-- once (3NF: code -> label, default_shelf_days).
-- The rows must match the Java enum FoodCategory; a test checks this.
-- =====================================================================

CREATE TABLE category (
    code               VARCHAR(30) NOT NULL,              -- FoodCategory enum name
    label              VARCHAR(40) NOT NULL,              -- shown in the UI
    default_shelf_days INT         NOT NULL,              -- pre-fills the expiry date
    CONSTRAINT pk_category PRIMARY KEY (code),
    CONSTRAINT uq_category_label UNIQUE (label),
    CONSTRAINT chk_category_shelf_days CHECK (default_shelf_days > 0)
);

INSERT INTO category (code, label, default_shelf_days) VALUES
('DAIRY',      'Dairy & Eggs',    7),
('VEGETABLES', 'Vegetables',      6),
('FRUITS',     'Fruits',          6),
('MEAT',       'Meat & Fish',     2),
('BAKERY',     'Bakery',          4),
('GRAINS',     'Grains & Pulses', 180),
('FROZEN',     'Frozen',          90),
('OTHER',      'Other',           14);

ALTER TABLE food_item
    ADD CONSTRAINT fk_food_item_category FOREIGN KEY (category) REFERENCES category (code);
