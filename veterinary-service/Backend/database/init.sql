CREATE DATABASE IF NOT EXISTS petconnect_veterinary CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- Compose creates the app user and grants privileges via MYSQL_USER / MYSQL_PASSWORD.
-- Hibernate generates the four tables on first boot. A separate isolated database is required for tests.
