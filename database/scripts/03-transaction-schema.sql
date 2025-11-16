-- Transaction Service Schema
-- Database: transaction_db

\c transaction_db;

-- Transaction Categories
CREATE TABLE IF NOT EXISTS transaction_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Transactions Table
CREATE TABLE IF NOT EXISTS transactions (
    id BIGSERIAL PRIMARY KEY,
    transaction_number VARCHAR(50) UNIQUE NOT NULL,
    source_account_id BIGINT NOT NULL,
    destination_account_id BIGINT,
    amount DECIMAL(15, 2) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) DEFAULT 'USD',
    type VARCHAR(20) NOT NULL CHECK (type IN ('PAYMENT', 'TRANSFER', 'DEPOSIT', 'WITHDRAWAL', 'REFUND')),
    category_id BIGINT REFERENCES transaction_categories(id),
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'CANCELLED')),
    description TEXT,
    transaction_date TIMESTAMP NOT NULL,
    saga_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_transactions_source ON transactions(source_account_id);
CREATE INDEX IF NOT EXISTS idx_transactions_destination ON transactions(destination_account_id);
CREATE INDEX IF NOT EXISTS idx_transactions_date ON transactions(transaction_date);
CREATE INDEX IF NOT EXISTS idx_transactions_status ON transactions(status);
CREATE INDEX IF NOT EXISTS idx_transactions_type ON transactions(type);
CREATE INDEX IF NOT EXISTS idx_transactions_saga ON transactions(saga_id);
CREATE INDEX IF NOT EXISTS idx_transactions_number ON transactions(transaction_number);

-- Insert default categories
INSERT INTO transaction_categories (name, description) VALUES
('PAYMENT', 'Payment transactions'),
('TRANSFER', 'Money transfer between accounts'),
('DEPOSIT', 'Deposit to account'),
('WITHDRAWAL', 'Withdrawal from account'),
('REFUND', 'Refund transaction'),
('FEE', 'Service fee'),
('INTEREST', 'Interest payment'),
('OTHER', 'Other transaction types')
ON CONFLICT (name) DO NOTHING;

\echo 'Transaction Service schema created successfully!'
