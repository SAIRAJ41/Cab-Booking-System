CREATE DATABASE cab_booking_db;

USE cab_booking_db;

CREATE TABLE admin(
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50),
    password VARCHAR(50)
);

INSERT INTO admin(username, password)
VALUES('admin','admin123');

CREATE TABLE customers(
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    phone VARCHAR(15),
    address VARCHAR(200)
);

CREATE TABLE drivers(
    driver_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    phone VARCHAR(15),
    license_no VARCHAR(50)
);

CREATE TABLE cabs(
    cab_id INT PRIMARY KEY AUTO_INCREMENT,
    cab_number VARCHAR(50),
    cab_type VARCHAR(50),
    driver_id INT,
    status VARCHAR(50),
    FOREIGN KEY(driver_id) REFERENCES drivers(driver_id)
);

CREATE TABLE bookings(
    booking_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT,
    cab_id INT,
    pickup_location VARCHAR(100),
    drop_location VARCHAR(100),
    booking_date DATE,
    fare DOUBLE,
    status VARCHAR(50),
    FOREIGN KEY(customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY(cab_id) REFERENCES cabs(cab_id)
);