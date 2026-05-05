-- ============================================================
--  Online Tourist Planner — MySQL Schema
--  Run this file in MySQL Workbench or CLI before launching
--  the application.
-- ============================================================

CREATE DATABASE IF NOT EXISTS tourist_planner;
USE tourist_planner;

-- -------------------------------------------------------
-- USERS  (role: ADMIN | USER)
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  UNIQUE NOT NULL,
    password    VARCHAR(100) NOT NULL,
    role        ENUM('ADMIN','USER') NOT NULL DEFAULT 'USER',
    email       VARCHAR(100),
    full_name   VARCHAR(100)
);

-- -------------------------------------------------------
-- VEHICLES
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS vehicles (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_type    VARCHAR(50)  NOT NULL,
    capacity        INT          NOT NULL,
    mileage         DOUBLE       NOT NULL,
    charge_per_km   DOUBLE       NOT NULL,
    misc_charges    DOUBLE       NOT NULL DEFAULT 0
);

-- -------------------------------------------------------
-- PACKAGES
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS packages (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    name              VARCHAR(100) NOT NULL,
    capacity          INT          NOT NULL,
    food_details      VARCHAR(255),
    accommodation     VARCHAR(255),
    sightseeing       VARCHAR(255),
    price_per_person  DOUBLE       NOT NULL DEFAULT 0,
    status            VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
);

-- -------------------------------------------------------
-- PACKAGE DESTINATIONS  (one package → many destinations)
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS package_destinations (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    package_id        INT          NOT NULL,
    destination_name  VARCHAR(100) NOT NULL,
    no_of_days_nights VARCHAR(50),
    FOREIGN KEY (package_id) REFERENCES packages(id) ON DELETE CASCADE
);

-- -------------------------------------------------------
-- SCHEDULES  (package assigned to a vehicle for dates)
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS schedules (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    package_id  INT  NOT NULL,
    vehicle_id  INT  NOT NULL,
    start_date  DATE NOT NULL,
    end_date    DATE NOT NULL,
    status      VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    FOREIGN KEY (package_id) REFERENCES packages(id),
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id)
);

-- -------------------------------------------------------
-- BOOKINGS
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS bookings (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    user_id             INT          NOT NULL,
    schedule_id         INT          NOT NULL,
    num_persons         INT          NOT NULL,
    total_cost          DOUBLE       NOT NULL,
    payment_status      VARCHAR(20)  NOT NULL DEFAULT 'PAID',
    credit_card_last4   VARCHAR(4),
    booked_at           TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)    REFERENCES users(id),
    FOREIGN KEY (schedule_id) REFERENCES schedules(id)
);

-- -------------------------------------------------------
-- SEED DATA
-- -------------------------------------------------------
INSERT IGNORE INTO users (username, password, role, email, full_name)
VALUES ('admin', 'admin123', 'ADMIN', 'admin@tourist.com', 'System Admin');

INSERT IGNORE INTO vehicles (vehicle_type, capacity, mileage, charge_per_km, misc_charges)
VALUES ('Luxury Bus', 40, 10.5, 25.00, 500.00),
       ('Mini Van',   12,  14.0, 18.00, 200.00),
       ('Sedan',       5,  18.0, 12.00, 100.00);

INSERT IGNORE INTO packages (name, capacity, food_details, accommodation, sightseeing, price_per_person, status)
VALUES ('Golden Triangle',  30, 'Breakfast & Dinner', '3-Star Hotel', 'Taj Mahal, Red Fort, Jaipur Palace', 8500.00, 'ACTIVE'),
       ('Kerala Backwaters', 20, 'All Meals',         'Houseboat Stay', 'Alleppey, Munnar, Kovalam',          12000.00, 'ACTIVE');

INSERT IGNORE INTO package_destinations (package_id, destination_name, no_of_days_nights)
VALUES (1, 'Delhi',  '2D/1N'),
       (1, 'Agra',   '1D/1N'),
       (1, 'Jaipur', '2D/2N'),
       (2, 'Kochi',  '1D/1N'),
       (2, 'Munnar', '2D/2N'),
       (2, 'Alleppey','2D/2N');
