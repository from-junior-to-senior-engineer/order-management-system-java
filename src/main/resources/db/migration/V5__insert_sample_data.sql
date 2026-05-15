-- Sample customers
INSERT INTO customers (email, first_name, last_name, phone, address) VALUES
    ('alice.johnson@example.com', 'Alice', 'Johnson', '+1-555-0101', '123 Main St, Springfield, IL'),
    ('bob.smith@example.com',     'Bob',   'Smith',   '+1-555-0102', '456 Oak Ave, Shelbyville, IL'),
    ('carol.white@example.com',   'Carol', 'White',   '+1-555-0103', '789 Pine Rd, Capital City, IL');

-- Sample products
INSERT INTO products (name, description, price, stock_qty) VALUES
    ('Laptop Pro 15',    'High-performance laptop with 15-inch display',    1299.99, 50),
    ('Wireless Mouse',   'Ergonomic wireless mouse with USB receiver',       29.99, 200),
    ('Mechanical Keyboard', 'RGB mechanical keyboard with Cherry MX switches', 149.99, 75),
    ('USB-C Hub',        '7-in-1 USB-C hub with HDMI and ethernet',          49.99, 150),
    ('Monitor 27"',      '4K IPS monitor with 144Hz refresh rate',           399.99, 30);

-- Sample orders
INSERT INTO orders (customer_id, status, total_amount, created_at) VALUES
    (1, 'PENDING',   1329.98, NOW() - INTERVAL '2 hours'),
    (2, 'CONFIRMED',  179.98, NOW() - INTERVAL '5 hours'),
    (3, 'SHIPPED',   3299.97, NOW() - INTERVAL '1 day');

-- Sample order items
INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES
    (1, 1, 1, 1299.99),
    (1, 2, 1,   29.99),
    (2, 3, 1,  149.99),
    (2, 2, 1,   29.99),
    (3, 5, 8,  399.99),
    (3, 4, 2,   49.99);
