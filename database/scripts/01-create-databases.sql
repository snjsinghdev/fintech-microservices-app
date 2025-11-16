-- Create all databases for microservices
-- Run this script as postgres superuser

-- Auth Service Database
CREATE DATABASE auth_db;

-- Transaction Service Database
CREATE DATABASE transaction_db;

-- Account Service Database
CREATE DATABASE account_db;

-- Notification Service Database
CREATE DATABASE notification_db;

-- SAGA Orchestrator Database
CREATE DATABASE saga_db;

-- Application Service Database
CREATE DATABASE application_db;

-- Form Config Service Database (Form Builder)
CREATE DATABASE formconfig_db;

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE auth_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE transaction_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE account_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE notification_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE saga_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE application_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE formconfig_db TO postgres;

\echo 'All databases created successfully!'
