-- SAGA Orchestrator Schema
-- Database: saga_db

\c saga_db;

-- SAGA Instances Table
CREATE TABLE IF NOT EXISTS saga_instances (
    id BIGSERIAL PRIMARY KEY,
    saga_type VARCHAR(50) NOT NULL CHECK (saga_type IN ('TRANSFER', 'PAYMENT', 'REFUND', 'WITHDRAWAL', 'DEPOSIT')),
    saga_data JSONB NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('STARTED', 'STEP_COMPLETED', 'COMPENSATING', 'COMPLETED', 'FAILED')),
    current_step INT DEFAULT 0,
    total_steps INT DEFAULT 0,
    error_message TEXT,
    compensation_reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

-- SAGA Steps Table
CREATE TABLE IF NOT EXISTS saga_steps (
    id BIGSERIAL PRIMARY KEY,
    saga_id BIGINT NOT NULL REFERENCES saga_instances(id) ON DELETE CASCADE,
    step_number INT NOT NULL,
    step_name VARCHAR(100) NOT NULL,
    service_name VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'FAILED', 'COMPENSATED', 'COMPENSATION_FAILED')),
    request_data JSONB,
    response_data JSONB,
    error_message TEXT,
    retry_count INT DEFAULT 0,
    max_retries INT DEFAULT 3,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    compensation_started_at TIMESTAMP,
    compensation_completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- SAGA Events Table (for audit and debugging)
CREATE TABLE IF NOT EXISTS saga_events (
    id BIGSERIAL PRIMARY KEY,
    saga_id BIGINT NOT NULL REFERENCES saga_instances(id) ON DELETE CASCADE,
    event_type VARCHAR(50) NOT NULL,
    event_data JSONB,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_saga_instances_status ON saga_instances(status);
CREATE INDEX IF NOT EXISTS idx_saga_instances_type ON saga_instances(saga_type);
CREATE INDEX IF NOT EXISTS idx_saga_instances_created ON saga_instances(created_at);
CREATE INDEX IF NOT EXISTS idx_saga_steps_saga ON saga_steps(saga_id);
CREATE INDEX IF NOT EXISTS idx_saga_steps_status ON saga_steps(status);
CREATE INDEX IF NOT EXISTS idx_saga_steps_service ON saga_steps(service_name);
CREATE INDEX IF NOT EXISTS idx_saga_events_saga ON saga_events(saga_id);
CREATE INDEX IF NOT EXISTS idx_saga_events_type ON saga_events(event_type);

-- View for SAGA monitoring
CREATE OR REPLACE VIEW saga_monitoring AS
SELECT 
    si.id,
    si.saga_type,
    si.status,
    si.current_step,
    si.total_steps,
    COUNT(ss.id) as completed_steps,
    si.created_at,
    si.updated_at,
    si.completed_at,
    EXTRACT(EPOCH FROM (COALESCE(si.completed_at, NOW()) - si.created_at)) as duration_seconds
FROM saga_instances si
LEFT JOIN saga_steps ss ON si.id = ss.saga_id AND ss.status = 'COMPLETED'
GROUP BY si.id;

\echo 'SAGA Orchestrator schema created successfully!'
