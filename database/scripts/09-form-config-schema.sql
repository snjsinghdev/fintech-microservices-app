-- Form Configuration Database Schema
-- This schema supports dynamic form builder with multi-page routing, conditional logic, and versioning

-- Create database (run separately if needed)
-- CREATE DATABASE formconfig_db;

-- Form Definitions Table
-- Stores the main form metadata
CREATE TABLE IF NOT EXISTS form_definitions (
    id BIGSERIAL PRIMARY KEY,
    form_type VARCHAR(100) NOT NULL UNIQUE,
    form_name VARCHAR(255) NOT NULL,
    description TEXT,
    application_type VARCHAR(100), -- account-opening, credit-card, etc.
    product_code VARCHAR(100), -- SAVINGS, CHECKING, PLATINUM_CARD, etc.
    is_multi_page BOOLEAN DEFAULT true,
    status VARCHAR(50) DEFAULT 'DRAFT', -- DRAFT, PUBLISHED, ARCHIVED
    created_by VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(100),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version INTEGER DEFAULT 1,
    parent_version_id BIGINT REFERENCES form_definitions(id)
);

CREATE INDEX idx_form_type ON form_definitions(form_type);
CREATE INDEX idx_status ON form_definitions(status);
CREATE INDEX idx_application_type ON form_definitions(application_type);

-- Form Pages Table
-- Stores individual pages within a form
CREATE TABLE IF NOT EXISTS form_pages (
    id BIGSERIAL PRIMARY KEY,
    form_definition_id BIGINT NOT NULL REFERENCES form_definitions(id) ON DELETE CASCADE,
    page_key VARCHAR(100) NOT NULL,
    page_title VARCHAR(255) NOT NULL,
    page_subtitle TEXT,
    sequence_order INTEGER NOT NULL,
    is_optional BOOLEAN DEFAULT false,
    icon VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(form_definition_id, page_key)
);

CREATE INDEX idx_form_page ON form_pages(form_definition_id);
CREATE INDEX idx_page_sequence ON form_pages(form_definition_id, sequence_order);

-- Form Fields Table
-- Stores field definitions for each page
CREATE TABLE IF NOT EXISTS form_fields (
    id BIGSERIAL PRIMARY KEY,
    page_id BIGINT NOT NULL REFERENCES form_pages(id) ON DELETE CASCADE,
    field_key VARCHAR(100) NOT NULL,
    field_type VARCHAR(50) NOT NULL, -- input, select, checkbox, radio, datepicker, etc.
    label VARCHAR(255) NOT NULL,
    placeholder VARCHAR(255),
    default_value TEXT,
    help_text TEXT,
    sequence_order INTEGER NOT NULL,
    required BOOLEAN DEFAULT false,
    readonly BOOLEAN DEFAULT false,
    field_group VARCHAR(100), -- For grouping fields (e.g., address group)
    column_width INTEGER DEFAULT 12, -- Bootstrap grid (1-12)
    validation_rules JSONB, -- JSON object with validation rules
    field_options JSONB, -- For select/radio/checkbox options
    props JSONB, -- Additional Formly field properties
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(page_id, field_key)
);

CREATE INDEX idx_page_fields ON form_fields(page_id);
CREATE INDEX idx_field_sequence ON form_fields(page_id, sequence_order);
CREATE INDEX idx_field_key ON form_fields(field_key);

-- Route Table
-- Defines navigation flow between pages
CREATE TABLE IF NOT EXISTS form_routes (
    id BIGSERIAL PRIMARY KEY,
    form_definition_id BIGINT NOT NULL REFERENCES form_definitions(id) ON DELETE CASCADE,
    from_page_id BIGINT REFERENCES form_pages(id) ON DELETE CASCADE,
    to_page_id BIGINT NOT NULL REFERENCES form_pages(id) ON DELETE CASCADE,
    route_type VARCHAR(50) DEFAULT 'NEXT', -- NEXT, PREVIOUS, CONDITIONAL, SKIP
    priority INTEGER DEFAULT 0, -- Higher priority routes evaluated first
    is_default BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_form_routes ON form_routes(form_definition_id);
CREATE INDEX idx_from_page ON form_routes(from_page_id);
CREATE INDEX idx_route_type ON form_routes(route_type);

-- Conditional Rules Table
-- Stores show/hide rules for fields and pages
CREATE TABLE IF NOT EXISTS conditional_rules (
    id BIGSERIAL PRIMARY KEY,
    form_definition_id BIGINT NOT NULL REFERENCES form_definitions(id) ON DELETE CASCADE,
    rule_name VARCHAR(255) NOT NULL,
    rule_type VARCHAR(50) NOT NULL, -- FIELD_VISIBILITY, PAGE_VISIBILITY, ROUTE_CONDITION
    target_type VARCHAR(50) NOT NULL, -- FIELD, PAGE, ROUTE
    target_id BIGINT NOT NULL, -- ID of field, page, or route
    condition_field VARCHAR(100) NOT NULL, -- Field to watch
    condition_operator VARCHAR(50) NOT NULL, -- EQUALS, NOT_EQUALS, GREATER_THAN, LESS_THAN, CONTAINS, IN, NOT_IN
    condition_value TEXT, -- Value to compare against
    action VARCHAR(50) NOT NULL, -- SHOW, HIDE, ENABLE, DISABLE, SKIP
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_rule_form ON conditional_rules(form_definition_id);
CREATE INDEX idx_rule_target ON conditional_rules(target_type, target_id);
CREATE INDEX idx_rule_type ON conditional_rules(rule_type);
CREATE INDEX idx_condition_field ON conditional_rules(condition_field);

-- Form Versions Table
-- Tracks all versions of forms for audit and rollback
CREATE TABLE IF NOT EXISTS form_versions (
    id BIGSERIAL PRIMARY KEY,
    form_definition_id BIGINT NOT NULL REFERENCES form_definitions(id) ON DELETE CASCADE,
    version_number INTEGER NOT NULL,
    configuration JSONB NOT NULL, -- Full JSON snapshot of form configuration
    change_summary TEXT,
    published_at TIMESTAMP,
    is_active BOOLEAN DEFAULT false,
    created_by VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(form_definition_id, version_number)
);

CREATE INDEX idx_version_form ON form_versions(form_definition_id);
CREATE INDEX idx_version_number ON form_versions(version_number);
CREATE INDEX idx_active_version ON form_versions(form_definition_id, is_active);

-- Product Configurations Table
-- Maps forms to specific products (account types, loan types, card types)
CREATE TABLE IF NOT EXISTS product_configurations (
    id BIGSERIAL PRIMARY KEY,
    product_code VARCHAR(100) NOT NULL UNIQUE,
    product_name VARCHAR(255) NOT NULL,
    product_category VARCHAR(100) NOT NULL, -- ACCOUNT, LOAN, CREDIT_CARD
    form_definition_id BIGINT REFERENCES form_definitions(id),
    is_active BOOLEAN DEFAULT true,
    configuration JSONB, -- Product-specific settings
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_product_code ON product_configurations(product_code);
CREATE INDEX idx_product_category ON product_configurations(product_category);

-- Form Builder Audit Log
-- Tracks all changes made by admins
CREATE TABLE IF NOT EXISTS form_audit_log (
    id BIGSERIAL PRIMARY KEY,
    form_definition_id BIGINT REFERENCES form_definitions(id) ON DELETE CASCADE,
    action VARCHAR(100) NOT NULL, -- CREATE, UPDATE, DELETE, PUBLISH, UNPUBLISH
    entity_type VARCHAR(50) NOT NULL, -- FORM, PAGE, FIELD, ROUTE, RULE
    entity_id BIGINT,
    changes JSONB, -- Detailed change information
    performed_by VARCHAR(100) NOT NULL,
    performed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_form ON form_audit_log(form_definition_id);
CREATE INDEX idx_audit_action ON form_audit_log(action);
CREATE INDEX idx_audit_user ON form_audit_log(performed_by);
CREATE INDEX idx_audit_date ON form_audit_log(performed_at);

-- User Roles (for superadmin access)
CREATE TABLE IF NOT EXISTS form_admin_roles (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    role VARCHAR(50) NOT NULL, -- SUPERADMIN, ADMIN, VIEWER
    permissions JSONB, -- Granular permissions
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_username ON form_admin_roles(username);
CREATE INDEX idx_role ON form_admin_roles(role);

-- Insert default superadmin
INSERT INTO form_admin_roles (username, role, permissions, is_active)
VALUES ('superadmin', 'SUPERADMIN', '{"all": true}'::jsonb, true)
ON CONFLICT (username) DO NOTHING;

-- Comments for documentation
COMMENT ON TABLE form_definitions IS 'Main form definitions with versioning support';
COMMENT ON TABLE form_pages IS 'Individual pages within multi-page forms';
COMMENT ON TABLE form_fields IS 'Field definitions with Formly configuration';
COMMENT ON TABLE form_routes IS 'Navigation routes between pages with conditional logic';
COMMENT ON TABLE conditional_rules IS 'Rules for showing/hiding fields and pages dynamically';
COMMENT ON TABLE form_versions IS 'Version history for rollback and audit';
COMMENT ON TABLE product_configurations IS 'Product-specific form configurations';
COMMENT ON TABLE form_audit_log IS 'Audit trail of all form builder actions';
COMMENT ON TABLE form_admin_roles IS 'Admin users with form builder access';
