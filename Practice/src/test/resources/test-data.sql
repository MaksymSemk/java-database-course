-- Insert a generic item
INSERT INTO base_items (name, description, price, weight)
VALUES ('Generic Tool', 'Basic utility', 10.00, 1.0);

-- Insert a Pipe
INSERT INTO pipes (name, description, price, weight, max_pressure_bar)
VALUES ('Industrial Pipe', 'Steel', 250.00, 45.0, 200);

-- Insert a Block
INSERT INTO blocks (name, description, price, weight, isolation, material)
VALUES ('Foundation Block', 'Concrete', 15.00, 25.0, 0.9, 2);