-- PostgreSQL Database Setup for Immortal Airlines
-- Run these commands as postgres superuser

-- Create database if it doesn't exist
CREATE DATABASE ars_db;

-- Connect to the database
\c ars_db;

-- Create user if it doesn't exist (with password)
CREATE USER ars_user WITH PASSWORD 'jojoPP99*';

-- Grant all privileges on database
GRANT ALL PRIVILEGES ON DATABASE ars_db TO ars_user;

-- Create schema if it doesn't exist
CREATE SCHEMA IF NOT EXISTS public;

-- Grant usage and create on public schema
GRANT USAGE ON SCHEMA public TO ars_user;
GRANT CREATE ON SCHEMA public TO ars_user;

-- Grant all privileges on all tables in public schema
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO ars_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO ars_user;

-- Set default privileges for future tables
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO ars_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO ars_user;

-- Make ars_user the owner of public schema (if needed)
ALTER SCHEMA public OWNER TO ars_user;