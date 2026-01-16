-- ISP Project Database Initialization Script
-- Run this after MySQL installation

-- Create databases
CREATE DATABASE IF NOT EXISTS hotspot CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS radius CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create users and grant privileges
-- For hotspot database
CREATE USER IF NOT EXISTS 'hotspot'@'localhost' IDENTIFIED BY 'ETNet@2024!';
GRANT ALL PRIVILEGES ON hotspot.* TO 'hotspot'@'localhost';

-- For radius database  
CREATE USER IF NOT EXISTS 'radius'@'localhost' IDENTIFIED BY 'ETNet@2024!';
GRANT ALL PRIVILEGES ON radius.* TO 'radius'@'localhost';

-- Flush privileges
FLUSH PRIVILEGES;

-- Show created databases
SHOW DATABASES;

-- Show users
SELECT User, Host FROM mysql.user WHERE User IN ('hotspot', 'radius');
