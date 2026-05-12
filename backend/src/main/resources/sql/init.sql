-- Reference initialization script for manual database setup.
-- The Spring Boot app also creates tables from schema.sql and seeds demo data
-- through DataInitializer so BCrypt passwords are generated correctly.

CREATE DATABASE IF NOT EXISTS finallyhome_mall
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE finallyhome_mall;

-- Start the Spring Boot application after creating the database.
-- Default seeded accounts:
-- admin / admin123
-- user  / user123
