-- ============================================================
-- FoodieExpress V2 - Complete Database Setup
-- Run this file in MySQL Workbench
-- ============================================================

CREATE DATABASE IF NOT EXISTS food_order_db;
USE food_order_db;

-- ============================================================
-- DROP existing tables to recreate cleanly (safe upgrade)
-- ============================================================
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS ratings;
DROP TABLE IF EXISTS favourites;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS daily_availability;
DROP TABLE IF EXISTS token_counter;
DROP TABLE IF EXISTS coupons;
DROP TABLE IF EXISTS menu;
DROP TABLE IF EXISTS admin;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- CREATE TABLES
-- ============================================================

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    profile_pic VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE admin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE menu (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    category VARCHAR(50) DEFAULT 'General',
    available BOOLEAN DEFAULT TRUE,
    image_path VARCHAR(500) DEFAULT NULL,
    is_veg BOOLEAN DEFAULT TRUE,
    preparation_time INT DEFAULT 10
);

CREATE TABLE coupons (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) UNIQUE NOT NULL,
    discount_percent INT NOT NULL,
    min_order_amount DECIMAL(10,2) DEFAULT 0,
    max_uses INT DEFAULT 100,
    used_count INT DEFAULT 0,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE token_counter (
    id INT PRIMARY KEY DEFAULT 1,
    last_token INT DEFAULT 0,
    last_reset DATE DEFAULT (CURRENT_DATE)
);

CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    discount_amount DECIMAL(10,2) DEFAULT 0,
    final_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) DEFAULT 'Preparing',
    payment_status VARCHAR(50) DEFAULT 'Pending',
    payment_mode VARCHAR(50) DEFAULT 'UPI',
    upi_id VARCHAR(100),
    token_number INT DEFAULT 0,
    coupon_code VARCHAR(20) DEFAULT NULL,
    special_instructions TEXT DEFAULT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    menu_id INT NOT NULL,
    quantity INT NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (menu_id) REFERENCES menu(id)
);

CREATE TABLE ratings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    menu_id INT NOT NULL,
    order_id INT NOT NULL,
    rating INT NOT NULL,
    review TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (menu_id) REFERENCES menu(id),
    FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE TABLE favourites (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    menu_id INT NOT NULL,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_fav (user_id, menu_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (menu_id) REFERENCES menu(id)
);

CREATE TABLE daily_availability (
    id INT AUTO_INCREMENT PRIMARY KEY,
    menu_id INT NOT NULL,
    date DATE NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    UNIQUE KEY unique_daily (menu_id, date),
    FOREIGN KEY (menu_id) REFERENCES menu(id)
);

-- ============================================================
-- INSERT DEFAULT DATA
-- ============================================================

INSERT INTO token_counter VALUES (1, 0, CURRENT_DATE);

INSERT INTO admin (email, password) VALUES ('admin@food.com', 'admin123');

INSERT INTO coupons (code, discount_percent, min_order_amount, max_uses) VALUES
('WELCOME10', 10, 100,  100),
('STUDENT20', 20, 200,  100),
('HUNGRY50',  50, 500,  50);

INSERT INTO menu (id, name, description, price, category, is_veg, preparation_time) VALUES
(1,  'Veg Burger',       'Crispy veggie patty with fresh lettuce, tomato, and special sauce', 120.00, 'Burgers',      TRUE,  8),
(2,  'Chicken Burger',   'Juicy grilled chicken with cheese and coleslaw',                    180.00, 'Burgers',      FALSE, 12),
(3,  'Paneer Pizza',     'Wood-fired pizza topped with paneer tikka and bell peppers',        280.00, 'Pizza',        TRUE,  20),
(4,  'Margherita Pizza', 'Classic pizza with mozzarella, tomato sauce, and fresh basil',     250.00, 'Pizza',        TRUE,  18),
(5,  'Veg Biryani',      'Fragrant basmati rice cooked with mixed vegetables and spices',    160.00, 'Rice',         TRUE,  15),
(6,  'Chicken Biryani',  'Aromatic rice with tender chicken pieces and saffron',             220.00, 'Rice',         FALSE, 20),
(7,  'Masala Dosa',      'Crispy dosa filled with spiced potato masala, served with sambar', 90.00,  'South Indian', TRUE,  10),
(8,  'Idli Sambar',      'Soft steamed rice cakes with piping hot sambar and chutneys',      70.00,  'South Indian', TRUE,  8),
(9,  'Pasta Arrabiata',  'Penne pasta in spicy tomato sauce with garlic and herbs',          190.00, 'Pasta',        TRUE,  15),
(10, 'Alfredo Pasta',    'Creamy white sauce pasta with mushrooms and parmesan',             200.00, 'Pasta',        TRUE,  15),
(11, 'Spring Rolls',     'Crispy vegetable rolls served with sweet chilli sauce',            110.00, 'Starters',     TRUE,  10),
(12, 'Chicken Tikka',    'Tandoor-grilled marinated chicken with mint chutney',              260.00, 'Starters',     FALSE, 20),
(13, 'Mango Lassi',      'Chilled yogurt drink blended with fresh Alphonso mangoes',         80.00,  'Beverages',    TRUE,  3),
(14, 'Cold Coffee',      'Rich cold brew coffee with vanilla ice cream',                     120.00, 'Beverages',    TRUE,  5),
(15, 'Gulab Jamun',      'Soft milk-solid dumplings soaked in rose-flavored sugar syrup',   60.00,  'Desserts',     TRUE,  5),
(16, 'Samosa (2 pcs)',   'Crispy pastry filled with spiced potatoes and peas',              40.00,  'Starters',     TRUE,  5),
(17, 'Veg Sandwich',     'Grilled sandwich with fresh vegetables and cheese',               80.00,  'Snacks',       TRUE,  8),
(18, 'French Fries',     'Golden crispy fries seasoned with herbs and spices',              90.00,  'Snacks',       TRUE,  8),
(19, 'Chocolate Shake',  'Rich thick chocolate milkshake with whipped cream',               110.00, 'Beverages',    TRUE,  5),
(20, 'Chole Bhature',    'Spicy chickpea curry served with fluffy deep-fried bread',        130.00, 'North Indian', TRUE,  15);

-- ============================================================
-- DONE! All tables created and data inserted successfully.
-- ============================================================
