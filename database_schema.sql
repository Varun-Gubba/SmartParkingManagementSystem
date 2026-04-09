-- ============================================
-- Smart Parking Management System Database Schema
-- ============================================

-- Drop existing database if it exists
DROP DATABASE IF EXISTS parking_system;

-- Create new database
CREATE DATABASE parking_system;
USE parking_system;

-- ============================================
-- Users Table
-- ============================================
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role = 'user'),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- Admins Table
-- ============================================
CREATE TABLE admins (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DELIMITER $$
CREATE TRIGGER admin_limit_before_insert
BEFORE INSERT ON admins
FOR EACH ROW
BEGIN
    DECLARE admin_count INT;
    SELECT COUNT(*) INTO admin_count FROM admins;
    IF admin_count >= 10 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Maximum number of admins reached';
    END IF;
END$$
DELIMITER ;

-- ============================================
-- Cities Table
-- ============================================
CREATE TABLE cities (
    city_id VARCHAR(20) PRIMARY KEY,
    city_name VARCHAR(100) NOT NULL UNIQUE,
    hourly_rate DECIMAL(10, 2) NOT NULL,
    total_slots INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- Parking Slots Table
-- ============================================
CREATE TABLE parking_slots (
    slot_id VARCHAR(50) PRIMARY KEY,
    city_id VARCHAR(20) NOT NULL,
    is_occupied BOOLEAN DEFAULT FALSE,
    vehicle_number VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (city_id) REFERENCES cities(city_id) ON DELETE CASCADE
);

-- ============================================
-- Bookings Table
-- ============================================
CREATE TABLE bookings (
    booking_id VARCHAR(50) PRIMARY KEY,
    user_id INT NOT NULL,
    slot_id VARCHAR(50) NOT NULL,
    city_id VARCHAR(20) NOT NULL,
    vehicle_number VARCHAR(50) NOT NULL,
    hours INT NOT NULL,
    total_fee DECIMAL(10, 2) NOT NULL,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (slot_id) REFERENCES parking_slots(slot_id) ON DELETE CASCADE,
    FOREIGN KEY (city_id) REFERENCES cities(city_id) ON DELETE CASCADE
);

-- ============================================
-- Notifications Table
-- ============================================
CREATE TABLE notifications (
    notification_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    booking_id VARCHAR(50),
    type VARCHAR(50) NOT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_read BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE SET NULL
);

-- ============================================
-- Insert Sample Admins
-- ============================================
INSERT INTO admins (username, password) VALUES
('varun_gubba', 'Varun@123');

-- ============================================
-- Insert Sample Users
-- ============================================
INSERT INTO users (username, password, role) VALUES
('user1', 'user123', 'user'),
('user2', 'password', 'user');

-- ============================================
-- Insert Sample Cities
-- ============================================
INSERT INTO cities (city_id, city_name, hourly_rate, total_slots) VALUES
('C001', 'New York', 5.0, 20),
('C002', 'Los Angeles', 4.0, 25),
('C003', 'Chicago', 3.5, 15);

-- ============================================
-- Insert Sample Parking Slots
-- ============================================
INSERT INTO parking_slots (slot_id, city_id, is_occupied, vehicle_number) VALUES
-- New York (20 slots)
('C001-1', 'C001', FALSE, NULL),
('C001-2', 'C001', FALSE, NULL),
('C001-3', 'C001', TRUE, 'ABC123'),
('C001-4', 'C001', FALSE, NULL),
('C001-5', 'C001', FALSE, NULL),
('C001-6', 'C001', FALSE, NULL),
('C001-7', 'C001', FALSE, NULL),
('C001-8', 'C001', TRUE, 'DEF456'),
('C001-9', 'C001', FALSE, NULL),
('C001-10', 'C001', FALSE, NULL),
('C001-11', 'C001', FALSE, NULL),
('C001-12', 'C001', FALSE, NULL),
('C001-13', 'C001', FALSE, NULL),
('C001-14', 'C001', FALSE, NULL),
('C001-15', 'C001', FALSE, NULL),
('C001-16', 'C001', FALSE, NULL),
('C001-17', 'C001', FALSE, NULL),
('C001-18', 'C001', FALSE, NULL),
('C001-19', 'C001', FALSE, NULL),
('C001-20', 'C001', FALSE, NULL),

-- Los Angeles (25 slots)
('C002-1', 'C002', FALSE, NULL),
('C002-2', 'C002', FALSE, NULL),
('C002-3', 'C002', TRUE, 'GHI789'),
('C002-4', 'C002', FALSE, NULL),
('C002-5', 'C002', FALSE, NULL),
('C002-6', 'C002', FALSE, NULL),
('C002-7', 'C002', FALSE, NULL),
('C002-8', 'C002', FALSE, NULL),
('C002-9', 'C002', FALSE, NULL),
('C002-10', 'C002', FALSE, NULL),
('C002-11', 'C002', FALSE, NULL),
('C002-12', 'C002', FALSE, NULL),
('C002-13', 'C002', FALSE, NULL),
('C002-14', 'C002', FALSE, NULL),
('C002-15', 'C002', FALSE, NULL),
('C002-16', 'C002', FALSE, NULL),
('C002-17', 'C002', FALSE, NULL),
('C002-18', 'C002', FALSE, NULL),
('C002-19', 'C002', FALSE, NULL),
('C002-20', 'C002', FALSE, NULL),
('C002-21', 'C002', FALSE, NULL),
('C002-22', 'C002', FALSE, NULL),
('C002-23', 'C002', FALSE, NULL),
('C002-24', 'C002', FALSE, NULL),
('C002-25', 'C002', FALSE, NULL),

-- Chicago (15 slots)
('C003-1', 'C003', FALSE, NULL),
('C003-2', 'C003', FALSE, NULL),
('C003-3', 'C003', TRUE, 'XYZ789'),
('C003-4', 'C003', FALSE, NULL),
('C003-5', 'C003', FALSE, NULL),
('C003-6', 'C003', FALSE, NULL),
('C003-7', 'C003', FALSE, NULL),
('C003-8', 'C003', FALSE, NULL),
('C003-9', 'C003', FALSE, NULL),
('C003-10', 'C003', FALSE, NULL),
('C003-11', 'C003', FALSE, NULL),
('C003-12', 'C003', FALSE, NULL),
('C003-13', 'C003', FALSE, NULL),
('C003-14', 'C003', FALSE, NULL),
('C003-15', 'C003', FALSE, NULL);

-- ============================================
-- Create Indexes for Better Performance
-- ============================================
CREATE INDEX idx_username ON users(username);
CREATE INDEX idx_city_id ON parking_slots(city_id);
CREATE INDEX idx_slot_id ON bookings(slot_id);
CREATE INDEX idx_city_bookings ON bookings(city_id);
CREATE INDEX idx_booking_date ON bookings(booking_date);

-- ============================================
-- Display confirmation
-- ============================================
SELECT 'Database setup completed successfully!' as Message;
SHOW TABLES;
