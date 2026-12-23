-- =====================================================================
-- SafeKitchen - database script (sample data + OFFICER account)
-- Run this in MySQL Workbench: File > Open SQL Script > Execute.
-- WARNING: it drops and recreates safekitchen_db (all existing data is removed).
-- The app creates tables on its own too; this script is for a clean start and
-- for the faculty demo. OFFICER is created ONLY here (brief requirement).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS safekitchen_db;
USE safekitchen_db;

DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS cleaning_logs;
DROP TABLE IF EXISTS stock_items;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS hotels;

-- Table 1: hotels (one hotel has many users, stock items, cleaning logs and reviews)
CREATE TABLE hotels (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    owner_name VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    license_no VARCHAR(50) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    approval_status VARCHAR(20) DEFAULT 'APPROVED',
    officer_remark VARCHAR(500),
    last_raid_date DATE,
    description VARCHAR(500),
    image_path VARCHAR(255)
);

-- Table 2: users (OFFICER, MANAGER, STAFF); hotel_id is NULL for OFFICER
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    hotel_id BIGINT NULL,
    duty_start TIME NULL,
    duty_end TIME NULL,
    CONSTRAINT fk_user_hotel FOREIGN KEY (hotel_id) REFERENCES hotels(id)
);

-- Table 3: stock_items (veg / non-veg stock of a hotel)
CREATE TABLE stock_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hotel_id BIGINT NOT NULL,
    added_by BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    type VARCHAR(10) NOT NULL,
    quantity INT NOT NULL,
    unit VARCHAR(20) NOT NULL,
    min_quantity INT NOT NULL DEFAULT 0,
    expiry_date DATE NOT NULL,
    entry_date DATE,
    task_action VARCHAR(30),
    assigned_to BIGINT NULL,
    task_date DATE,
    task_done BOOLEAN,
    CONSTRAINT fk_stock_hotel FOREIGN KEY (hotel_id) REFERENCES hotels(id),
    CONSTRAINT fk_stock_user FOREIGN KEY (added_by) REFERENCES users(id),
    CONSTRAINT fk_stock_assigned FOREIGN KEY (assigned_to) REFERENCES users(id)
);

-- Table 4: cleaning_logs (one log per hotel, per area, per day)
CREATE TABLE cleaning_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hotel_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    log_date DATE NOT NULL,
    area VARCHAR(20) NOT NULL,
    work_done VARCHAR(255) NOT NULL,
    temperature DOUBLE NOT NULL,
    CONSTRAINT fk_clean_hotel FOREIGN KEY (hotel_id) REFERENCES hotels(id),
    CONSTRAINT fk_clean_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT uq_clean_hotel_area_day UNIQUE (hotel_id, area, log_date)
);

-- Table 5: reviews (customers, no login needed)
CREATE TABLE reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hotel_id BIGINT NOT NULL,
    customer_name VARCHAR(60) NOT NULL,
    rating INT NOT NULL,
    comment VARCHAR(500) NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_review_hotel FOREIGN KEY (hotel_id) REFERENCES hotels(id)
);

-- ---------- SAMPLE DATA ----------

INSERT INTO hotels (name, owner_name, address, license_no, status, approval_status, officer_remark, last_raid_date, description) VALUES
('Hotel Sagar Veg Palace', 'Ramesh Sharma', 'MP Nagar, Bhopal', 'FSSAI-MP-1001', 'ACTIVE', 'APPROVED', NULL, NULL,
 'Pure vegetarian kitchen serving breakfast, lunch and dinner.'),
('Royal Non-Veg Dhaba', 'Imran Khan', 'New Market, Bhopal', 'FSSAI-MP-1002', 'WARNING', 'APPROVED',
 'Fridge temperature was high during last raid', '2026-12-01', 'Non-veg dhaba famous for tandoor dishes.');

-- Officer (password = Officer@123). Created ONLY by this script.
INSERT INTO users (name, email, password, role, hotel_id, duty_start, duty_end) VALUES
('Anita Verma (Officer)', 'officer@safekitchen.gov.in', '$2b$10$2K1V9o.p4JRcHq/oGK3hUerbwxRifhWISgNHCrVAlR8d.D.XxkI9a', 'OFFICER', NULL, NULL, NULL);

-- Manager of hotel 1 (password = Manager@123)
INSERT INTO users (name, email, password, role, hotel_id, duty_start, duty_end) VALUES
('Ramesh Sharma', 'manager@sagar.com', '$2b$10$MU.HiOTVO.uREqixSPHQeOoNd0gMccc3mrCAjr2yNb46sN9oenigC', 'MANAGER', 1, '08:00', '16:00');

-- Staff (password = Staff@123)
INSERT INTO users (name, email, password, role, hotel_id, duty_start, duty_end) VALUES
('Suresh Yadav', 'staff@sagar.com', '$2b$10$d8DxbdZ2koyukCvGKGoGfuiJ2PUZcscTIz9BsPTBlkdCfAzJ7Afpu', 'STAFF', 1, '10:00', '18:00'),
('Pooja Patel', 'pooja@sagar.com', '$2b$10$d8DxbdZ2koyukCvGKGoGfuiJ2PUZcscTIz9BsPTBlkdCfAzJ7Afpu', 'STAFF', 1, '14:00', '22:00');

-- Stock (added_by: Suresh id 3, Pooja id 4). Pooja has one open task from manager.
INSERT INTO stock_items (hotel_id, added_by, name, type, quantity, unit, min_quantity, expiry_date, entry_date, task_action, assigned_to, task_date, task_done) VALUES
(1, 3, 'Paneer', 'VEG', 12, 'kg', 0, '2026-12-16', '2026-12-12', 'USE_FIRST', NULL, NULL, NULL),
(1, 3, 'Tomato', 'VEG', 3, 'kg', 0, '2026-12-25', '2026-12-13', NULL, NULL, NULL, NULL),
(1, 3, 'Milk', 'VEG', 20, 'litre', 0, '2026-12-10', '2026-12-10', 'CHECK_QUALITY', 3, '2026-12-16', 0),
(1, 4, 'Rice', 'VEG', 50, 'kg', 0, '2027-06-30', '2026-12-14', 'REORDER', 4, '2026-12-16', 0),
(1, 4, 'Chicken', 'NONVEG', 8, 'kg', 0, '2026-12-15', '2026-12-14', 'CHECK_QUALITY', 4, '2026-12-16', 0);

-- Cleaning logs (by Suresh, id 3)
INSERT INTO cleaning_logs (hotel_id, user_id, log_date, area, work_done, temperature) VALUES
(1, 3, '2026-12-14', 'KITCHEN', 'Floor and counters cleaned', 24.5),
(1, 3, '2026-12-14', 'FRIDGE', 'Fridge cleaned and checked', 4.0),
(1, 3, '2026-12-13', 'KITCHEN', 'Full kitchen deep clean', 25.0);

-- Customer reviews
INSERT INTO reviews (hotel_id, customer_name, rating, comment, created_at) VALUES
(1, 'Ramesh Gupta', 5, 'Food was fresh and the kitchen looked very clean.', '2026-12-12 13:30:00'),
(1, 'Neha Verma', 4, 'Good service, a bit crowded at lunch time.', '2026-12-13 20:10:00'),
(1, 'Vikas Tiwari', 2, 'Waited too long for food.', '2026-12-14 09:05:00'),
(2, 'Rahul Jain', 1, 'Bad smell near the kitchen area.', '2026-12-05 19:45:00'),
(2, 'Anjali Singh', 2, 'Food quality has dropped recently.', '2026-12-09 21:00:00');
