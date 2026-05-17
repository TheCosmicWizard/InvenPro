-- ============================================================
-- Step 1: Create the eduplus-inventory database
-- Run this file first in MySQL Workbench
-- ============================================================

CREATE DATABASE IF NOT EXISTS `eduplus-inventory`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `eduplus-inventory`;

SELECT 'Database eduplus-inventory created successfully' AS status;
