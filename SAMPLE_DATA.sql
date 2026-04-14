-- Sample SQL data for E-Commerce Application
-- Run this after the application creates the tables

-- Insert Sample Categories
INSERT INTO categories (name, description, created_at, updated_at) VALUES
('Electronics', 'Electronic devices and gadgets', NOW(), NOW()),
('Clothing', 'Apparel and accessories', NOW(), NOW()),
('Books', 'Digital and physical books', NOW(), NOW()),
('Home & Garden', 'Home and garden items', NOW(), NOW()),
('Sports & Outdoors', 'Sports equipment and outdoor gear', NOW(), NOW());

-- Insert Sample Products
INSERT INTO products (name, description, price, stock_quantity, sku, category_id, is_active, created_at, updated_at) VALUES
('Laptop Pro 15', 'High-performance laptop with Intel i7', 1299.99, 50, 'LAPTOP-001', 1, true, NOW(), NOW()),
('Wireless Mouse', 'Ergonomic wireless mouse', 29.99, 200, 'MOUSE-001', 1, true, NOW(), NOW()),
('USB-C Cable', 'High-speed USB-C charging cable', 14.99, 500, 'CABLE-001', 1, true, NOW(), NOW()),
('T-Shirt', 'Premium cotton t-shirt', 19.99, 300, 'TSHIRT-001', 2, true, NOW(), NOW()),
('Jeans', 'Classic blue denim jeans', 49.99, 150, 'JEANS-001', 2, true, NOW(), NOW()),
('Running Shoes', 'Professional running shoes', 89.99, 100, 'SHOES-001', 5, true, NOW(), NOW()),
('Java Programming', 'Learn Java from scratch', 39.99, 75, 'BOOK-JAVA', 3, true, NOW(), NOW()),
('Spring Boot Guide', 'Complete Spring Boot guide', 44.99, 60, 'BOOK-SPRING', 3, true, NOW(), NOW()),
('Coffee Table', 'Modern wooden coffee table', 199.99, 30, 'TABLE-001', 4, true, NOW(), NOW()),
('Garden Tool Set', 'Complete garden tool set', 79.99, 40, 'TOOLS-001', 4, true, NOW(), NOW());

-- Insert Sample Users
INSERT INTO users (name, email, password, phone, address, city, state, postal_code, country, created_at, updated_at) VALUES
('John Doe', 'john@example.com', 'password123', '1234567890', '123 Main St', 'New York', 'NY', '10001', 'USA', NOW(), NOW()),
('Jane Smith', 'jane@example.com', 'password123', '9876543210', '456 Oak Ave', 'Los Angeles', 'CA', '90001', 'USA', NOW(), NOW()),
('Mike Johnson', 'mike@example.com', 'password123', '5555555555', '789 Pine Rd', 'Chicago', 'IL', '60601', 'USA', NOW(), NOW());

-- Insert Sample Carts
INSERT INTO carts (user_id, total_price, created_at, updated_at) VALUES
(1, 0.00, NOW(), NOW()),
(2, 0.00, NOW(), NOW()),
(3, 0.00, NOW(), NOW());

-- Insert Sample Orders
INSERT INTO orders (user_id, order_number, status, total_price, shipping_address, billing_address, shipping_method, order_date, created_at, updated_at) VALUES
(1, 'ORD-1704067200000', 'DELIVERED', 1329.98, '123 Main St, New York, NY 10001', '123 Main St, New York, NY 10001', 'Express Shipping', NOW(), NOW(), NOW()),
(2, 'ORD-1704153600000', 'SHIPPED', 249.97, '456 Oak Ave, Los Angeles, CA 90001', '456 Oak Ave, Los Angeles, CA 90001', 'Standard Shipping', NOW(), NOW(), NOW());

-- Insert Sample Cart Items
INSERT INTO cart_items (cart_id, product_id, quantity, price_per_unit, added_at) VALUES
(1, 1, 1, 1299.99, NOW()),
(2, 4, 2, 19.99, NOW()),
(3, 6, 1, 89.99, NOW());

-- Insert Sample Order Items
INSERT INTO order_items (order_id, product_id, quantity, price_at_purchase, subtotal) VALUES
(1, 1, 1, 1299.99, 1299.99),
(1, 2, 1, 29.99, 29.99),
(2, 4, 3, 19.99, 59.97);

-- Query to view all data
-- SELECT * FROM categories;
-- SELECT * FROM products;
-- SELECT * FROM users;
-- SELECT * FROM carts;
-- SELECT * FROM cart_items;
-- SELECT * FROM orders;
-- SELECT * FROM order_items;
