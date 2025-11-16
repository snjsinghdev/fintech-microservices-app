-- Account Service Schema
-- Database: account_db

\c account_db;

-- Accounts Table
CREATE TABLE IF NOT EXISTS accounts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    account_number VARCHAR(50) UNIQUE NOT NULL,
    account_type VARCHAR(20) NOT NULL CHECK (account_type IN ('SAVINGS', 'CHECKING', 'BUSINESS')),
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00 CHECK (balance >= 0),
    reserved_balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00 CHECK (reserved_balance >= 0),
    currency VARCHAR(3) DEFAULT 'USD',
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_balance_sufficient CHECK (balance >= reserved_balance)
);

-- Account Operations Table (for audit trail and idempotency)
CREATE TABLE IF NOT EXISTS account_operations (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL REFERENCES accounts(id),
    operation_type VARCHAR(20) NOT NULL CHECK (operation_type IN ('CREDIT', 'DEBIT', 'RESERVE', 'RELEASE')),
    amount DECIMAL(15, 2) NOT NULL CHECK (amount > 0),
    balance_before DECIMAL(15, 2) NOT NULL,
    balance_after DECIMAL(15, 2) NOT NULL,
    reserved_balance_before DECIMAL(15, 2) NOT NULL,
    reserved_balance_after DECIMAL(15, 2) NOT NULL,
    reference_id VARCHAR(100),
    idempotency_key VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_accounts_user ON accounts(user_id);
CREATE INDEX IF NOT EXISTS idx_accounts_number ON accounts(account_number);
CREATE INDEX IF NOT EXISTS idx_accounts_status ON accounts(status);
CREATE INDEX IF NOT EXISTS idx_operations_account ON account_operations(account_id);
CREATE INDEX IF NOT EXISTS idx_operations_reference ON account_operations(reference_id);
CREATE INDEX IF NOT EXISTS idx_operations_idempotency ON account_operations(idempotency_key);
CREATE INDEX IF NOT EXISTS idx_operations_created ON account_operations(created_at);

\echo 'Account Service schema created successfully!'
