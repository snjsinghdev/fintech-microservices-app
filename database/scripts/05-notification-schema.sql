-- Notification Service Schema
-- Database: notification_db

\c notification_db;

-- Notifications Table
CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL CHECK (type IN ('EMAIL', 'SMS', 'IN_APP', 'PUSH')),
    category VARCHAR(50) NOT NULL CHECK (category IN ('TRANSACTION', 'SECURITY', 'SYSTEM', 'MARKETING', 'ALERT')),
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT false,
    metadata JSONB,
    sent_at TIMESTAMP,
    read_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Notification Templates
CREATE TABLE IF NOT EXISTS notification_templates (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    type VARCHAR(20) NOT NULL,
    category VARCHAR(50) NOT NULL,
    subject VARCHAR(255),
    template_content TEXT NOT NULL,
    variables JSONB,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_notifications_user ON notifications(user_id);
CREATE INDEX IF NOT EXISTS idx_notifications_read ON notifications(is_read);
CREATE INDEX IF NOT EXISTS idx_notifications_created ON notifications(created_at);
CREATE INDEX IF NOT EXISTS idx_notifications_type ON notifications(type);
CREATE INDEX IF NOT EXISTS idx_notifications_category ON notifications(category);

-- Insert default templates
INSERT INTO notification_templates (name, type, category, subject, template_content, variables) VALUES
('transaction_completed', 'EMAIL', 'TRANSACTION', 'Transaction Completed', 
 'Your transaction of {amount} {currency} has been completed successfully. Transaction ID: {transactionId}',
 '{"variables": ["amount", "currency", "transactionId"]}'),
 
('transaction_failed', 'EMAIL', 'TRANSACTION', 'Transaction Failed',
 'Your transaction of {amount} {currency} has failed. Reason: {reason}',
 '{"variables": ["amount", "currency", "reason"]}'),
 
('account_credited', 'IN_APP', 'TRANSACTION', 'Account Credited',
 'Your account {accountNumber} has been credited with {amount} {currency}',
 '{"variables": ["accountNumber", "amount", "currency"]}'),
 
('account_debited', 'IN_APP', 'TRANSACTION', 'Account Debited',
 'Your account {accountNumber} has been debited with {amount} {currency}',
 '{"variables": ["accountNumber", "amount", "currency"]}'),
 
('security_alert', 'SMS', 'SECURITY', 'Security Alert',
 'Unusual activity detected on your account. Please verify.',
 '{"variables": []}')
ON CONFLICT (name) DO NOTHING;

\echo 'Notification Service schema created successfully!'
