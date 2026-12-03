-- Sample products (inserted only if missing)
INSERT INTO products (name, description, price)
SELECT 'Notebook', '200 page ruled notebook', 60.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Notebook');

INSERT INTO products (name, description, price)
SELECT 'Gel Pen', 'Blue ink, pack of five', 50.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Gel Pen');

INSERT INTO products (name, description, price)
SELECT 'Backpack', 'Water resistant college backpack', 900.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Backpack');
