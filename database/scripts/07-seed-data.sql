-- Seed Data for Demo
-- Insert demo users, accounts, and transactions

\c auth_db;

-- Demo Users
-- Password for all users: Demo123!
-- Hashed using BCrypt with strength 10
INSERT INTO users (username, email, password_hash, role_id, is_active) VALUES
('admin', 'admin@fintech.demo', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, true),
('manager', 'manager@fintech.demo', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, true),
('johndemo', 'user@fintech.demo', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, true),
('janesample', 'jane@fintech.demo', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, true),
('bobtest', 'bob@fintech.demo', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, true),
('alicedemo', 'alice@fintech.demo', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, true)
ON CONFLICT (email) DO NOTHING;

\c account_db;

-- Demo Accounts
INSERT INTO accounts (user_id, account_number, account_type, balance, status) VALUES
(1, 'DEMO-ACC-001', 'CHECKING', 50000.00, 'ACTIVE'),
(1, 'DEMO-ACC-002', 'SAVINGS', 100000.00, 'ACTIVE'),
(2, 'DEMO-ACC-003', 'CHECKING', 30000.00, 'ACTIVE'),
(3, 'DEMO-ACC-004', 'CHECKING', 15000.00, 'ACTIVE'),
(3, 'DEMO-ACC-005', 'SAVINGS', 25000.00, 'ACTIVE'),
(4, 'DEMO-ACC-006', 'CHECKING', 8500.00, 'ACTIVE'),
(5, 'DEMO-ACC-007', 'BUSINESS', 75000.00, 'ACTIVE'),
(6, 'DEMO-ACC-008', 'CHECKING', 5000.00, 'ACTIVE')
ON CONFLICT (account_number) DO NOTHING;

\c transaction_db;

-- Demo Transactions (last 6 months)
-- Generate realistic transaction history
INSERT INTO transactions (transaction_number, source_account_id, destination_account_id, amount, type, category_id, status, description, transaction_date) VALUES
-- Recent transactions (last week)
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 1, 2, 500.00, 'TRANSFER', 2, 'COMPLETED', 'Transfer to savings', NOW() - INTERVAL '1 day'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 3, 4, 250.00, 'TRANSFER', 2, 'COMPLETED', 'Payment to John Demo', NOW() - INTERVAL '2 days'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 5, NULL, 1000.00, 'DEPOSIT', 3, 'COMPLETED', 'Salary deposit', NOW() - INTERVAL '3 days'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 4, 6, 75.50, 'PAYMENT', 1, 'COMPLETED', 'Coffee shop payment', NOW() - INTERVAL '4 days'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 7, 8, 350.00, 'PAYMENT', 1, 'COMPLETED', 'Service payment', NOW() - INTERVAL '5 days'),

-- Last month
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 1, NULL, 200.00, 'WITHDRAWAL', 4, 'COMPLETED', 'ATM withdrawal', NOW() - INTERVAL '10 days'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 2, 3, 1500.00, 'TRANSFER', 2, 'COMPLETED', 'Monthly rent', NOW() - INTERVAL '15 days'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 4, NULL, 50.00, 'WITHDRAWAL', 4, 'COMPLETED', 'ATM withdrawal', NOW() - INTERVAL '18 days'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 5, NULL, 3000.00, 'DEPOSIT', 3, 'COMPLETED', 'Salary deposit', NOW() - INTERVAL '20 days'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 6, 7, 425.00, 'PAYMENT', 1, 'COMPLETED', 'Utility bill payment', NOW() - INTERVAL '22 days'),

-- 2 months ago
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 1, 4, 800.00, 'TRANSFER', 2, 'COMPLETED', 'Gift transfer', NOW() - INTERVAL '45 days'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 3, NULL, 150.00, 'WITHDRAWAL', 4, 'COMPLETED', 'ATM withdrawal', NOW() - INTERVAL '50 days'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 5, NULL, 3000.00, 'DEPOSIT', 3, 'COMPLETED', 'Salary deposit', NOW() - INTERVAL '52 days'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 7, 6, 2500.00, 'PAYMENT', 1, 'COMPLETED', 'Contractor payment', NOW() - INTERVAL '55 days'),

-- 3 months ago
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 2, 5, 5000.00, 'TRANSFER', 2, 'COMPLETED', 'Investment transfer', NOW() - INTERVAL '80 days'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 4, NULL, 100.00, 'WITHDRAWAL', 4, 'COMPLETED', 'ATM withdrawal', NOW() - INTERVAL '85 days'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 1, NULL, 10.00, 'PAYMENT', 6, 'COMPLETED', 'Monthly account fee', NOW() - INTERVAL '90 days'),

-- Some failed and pending transactions
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 6, 7, 50000.00, 'TRANSFER', 2, 'FAILED', 'Insufficient funds', NOW() - INTERVAL '5 days'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 8, NULL, 100.00, 'WITHDRAWAL', 4, 'PENDING', 'ATM withdrawal pending', NOW() - INTERVAL '1 hour'),
('TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'), 3, 4, 500.00, 'TRANSFER', 2, 'CANCELLED', 'User cancelled', NOW() - INTERVAL '2 days');

-- More historical transactions to reach ~50 total
-- Add varied amounts and types across all accounts
DO $$
DECLARE
    i INT;
    src_account INT;
    dst_account INT;
    rand_amount DECIMAL(10,2);
BEGIN
    FOR i IN 1..30 LOOP
        src_account := (FLOOR(RANDOM() * 8) + 1)::INT;
        dst_account := (FLOOR(RANDOM() * 8) + 1)::INT;
        rand_amount := (FLOOR(RANDOM() * 5000) + 10)::DECIMAL(10,2);
        
        INSERT INTO transactions (
            transaction_number, 
            source_account_id, 
            destination_account_id, 
            amount, 
            type, 
            category_id, 
            status, 
            description, 
            transaction_date
        ) VALUES (
            'TXN-' || LPAD(FLOOR(RANDOM() * 100000)::TEXT, 5, '0'),
            src_account,
            CASE WHEN RANDOM() > 0.3 THEN dst_account ELSE NULL END,
            rand_amount,
            CASE 
                WHEN RANDOM() < 0.3 THEN 'PAYMENT'
                WHEN RANDOM() < 0.6 THEN 'TRANSFER'
                WHEN RANDOM() < 0.8 THEN 'DEPOSIT'
                ELSE 'WITHDRAWAL'
            END,
            (FLOOR(RANDOM() * 4) + 1)::INT,
            CASE 
                WHEN RANDOM() < 0.95 THEN 'COMPLETED'
                WHEN RANDOM() < 0.98 THEN 'FAILED'
                ELSE 'PENDING'
            END,
            'Demo transaction ' || i,
            NOW() - (RANDOM() * INTERVAL '180 days')
        );
    END LOOP;
END $$;

\c notification_db;

-- Demo Notifications
INSERT INTO notifications (user_id, type, category, title, message, is_read, created_at) VALUES
(1, 'IN_APP', 'TRANSACTION', 'Transfer Completed', 'Your transfer of $500.00 has been completed successfully.', true, NOW() - INTERVAL '1 day'),
(1, 'EMAIL', 'SECURITY', 'Security Alert', 'New device logged into your account.', false, NOW() - INTERVAL '2 days'),
(3, 'IN_APP', 'TRANSACTION', 'Payment Received', 'You received a payment of $250.00 from Manager Demo.', true, NOW() - INTERVAL '2 days'),
(4, 'IN_APP', 'TRANSACTION', 'Deposit Successful', 'Your account has been credited with $1000.00.', true, NOW() - INTERVAL '3 days'),
(5, 'SMS', 'ALERT', 'Low Balance Alert', 'Your account balance is below $100.', false, NOW() - INTERVAL '1 day'),
(6, 'IN_APP', 'SYSTEM', 'Welcome', 'Welcome to FinTech Dashboard! Your account is now active.', true, NOW() - INTERVAL '30 days');

\echo '';
\echo '====================================';
\echo 'Demo data seeded successfully!';
\echo '====================================';
\echo '';
\echo 'Demo Credentials:';
\echo '  Admin:   admin@fintech.demo / Demo123!';
\echo '  Manager: manager@fintech.demo / Demo123!';
\echo '  User:    user@fintech.demo / Demo123!';
\echo '';
\echo 'Demo Accounts: DEMO-ACC-001 through DEMO-ACC-008';
\echo 'Demo Transactions: ~50 transactions over last 6 months';
\echo '====================================';
