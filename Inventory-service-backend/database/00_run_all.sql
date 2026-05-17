-- ================================================================
-- eduplus-inventory : Complete Database Setup Script
-- Run this entire file in MySQL Workbench to set up everything
-- ================================================================

-- Step 1: Create database
CREATE DATABASE IF NOT EXISTS `eduplus-inventory`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `eduplus-inventory`;

-- Step 2: Source all table scripts
SOURCE 02_create_tables.sql;

-- Step 3: Source indexes
SOURCE 03_create_indexes.sql;

SELECT 'eduplus-inventory database setup complete!' AS result;
SHOW TABLES;
