-- 1. Drop existing tables and sequences
-- CASCADE ensures that all associated constraints/indexes are also removed
DROP TABLE IF EXISTS pipes CASCADE;
DROP TABLE IF EXISTS blocks CASCADE;
DROP TABLE IF EXISTS base_items CASCADE;
DROP SEQUENCE IF EXISTS item_hierarchy_seq CASCADE;

-- 2. Re-create the shared sequence for IDs
CREATE SEQUENCE item_hierarchy_seq START WITH 1 INCREMENT BY 1;

-- 3. Create the Base table
CREATE TABLE base_items (
                            id INTEGER PRIMARY KEY DEFAULT nextval('item_hierarchy_seq'),
                            name VARCHAR(255) NOT NULL,
                            description TEXT,
                            price NUMERIC(19, 2),
                            weight DOUBLE PRECISION
);

-- 4. Create the Pipes table (Inheritance: BaseItem + max_pressure_bar)
CREATE TABLE pipes (
                       id INTEGER PRIMARY KEY DEFAULT nextval('item_hierarchy_seq'),
                       name VARCHAR(255) NOT NULL,
                       description TEXT,
                       price NUMERIC(19, 2),
                       weight DOUBLE PRECISION,
                       max_pressure_bar INTEGER
);

-- 5. Create the Blocks table (Inheritance: BaseItem + isolation + material)
CREATE TABLE blocks (
                        id INTEGER PRIMARY KEY DEFAULT nextval('item_hierarchy_seq'),
                        name VARCHAR(255) NOT NULL,
                        description TEXT,
                        price NUMERIC(19, 2),
                        weight DOUBLE PRECISION,
                        isolation DOUBLE PRECISION,
                        material INTEGER
);