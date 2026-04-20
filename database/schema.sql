CREATE DATABASE IF NOT EXISTS smart_parking;
USE smart_parking;

CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    email VARCHAR(100) UNIQUE,
    password VARCHAR(100),
    role VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS parking_slots (
    slot_id INT PRIMARY KEY AUTO_INCREMENT,
    slot_number VARCHAR(20) UNIQUE,
    status VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS reservations (
    reservation_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    slot_id INT,
    time_in DATETIME,
    time_out DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (slot_id) REFERENCES parking_slots(slot_id)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    reservation_id INT,
    amount DECIMAL(10,2),
    payment_date DATETIME,
    FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id)
);

-- Insert a default Admin user (Password is 'admin')
INSERT IGNORE INTO users (name, email, password, role) VALUES ('Admin', 'admin@smartparking.com', 'admin', 'Admin');

-- Insert some default parking slots
INSERT IGNORE INTO parking_slots (slot_number, status) VALUES ('A1', 'available');
INSERT IGNORE INTO parking_slots (slot_number, status) VALUES ('A2', 'available');
INSERT IGNORE INTO parking_slots (slot_number, status) VALUES ('A3', 'available');
INSERT IGNORE INTO parking_slots (slot_number, status) VALUES ('B1', 'available');
INSERT IGNORE INTO parking_slots (slot_number, status) VALUES ('B2', 'available');
