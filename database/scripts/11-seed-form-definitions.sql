-- Seed Form Definitions for Multi-Page Forms
-- This script creates complete multi-page form configurations in the form-config-service

\c formconfig_db;

-- =============================================================================
-- 1. ACCOUNT OPENING FORM (4 pages)
-- =============================================================================

-- Create Account Opening Form Definition
INSERT INTO form_definitions (form_type, form_name, description, application_type, product_code, is_multi_page, status, created_by, created_at, version)
VALUES (
    'ACCOUNT_OPENING',
    'Account Opening Application',
    'Multi-page form for opening checking, savings, or business accounts',
    'account-opening',
    'ACCOUNT',
    true,
    'PUBLISHED',
    'superadmin',
    CURRENT_TIMESTAMP,
    1
)
ON CONFLICT (form_type) DO UPDATE SET
    form_name = EXCLUDED.form_name,
    description = EXCLUDED.description,
    is_multi_page = EXCLUDED.is_multi_page,
    status = EXCLUDED.status,
    updated_at = CURRENT_TIMESTAMP;

-- Get the form_definition_id
DO $$
DECLARE
    form_id BIGINT;
    page1_id BIGINT;
    page2_id BIGINT;
    page3_id BIGINT;
    page4_id BIGINT;
BEGIN
    SELECT id INTO form_id FROM form_definitions WHERE form_type = 'ACCOUNT_OPENING';
    
    -- Page 1: Personal Information
    INSERT INTO form_pages (form_definition_id, page_key, page_title, page_subtitle, sequence_order, is_optional, icon)
    VALUES (form_id, 'personal-info', 'Personal Information', 'Tell us about yourself', 1, false, 'person')
    ON CONFLICT (form_definition_id, page_key) DO UPDATE SET
        page_title = EXCLUDED.page_title,
        page_subtitle = EXCLUDED.page_subtitle,
        sequence_order = EXCLUDED.sequence_order
    RETURNING id INTO page1_id;
    
    -- Page 2: Address & Employment
    INSERT INTO form_pages (form_definition_id, page_key, page_title, page_subtitle, sequence_order, is_optional, icon)
    VALUES (form_id, 'address-employment', 'Address & Employment', 'Where you live and work', 2, false, 'home')
    ON CONFLICT (form_definition_id, page_key) DO UPDATE SET
        page_title = EXCLUDED.page_title,
        sequence_order = EXCLUDED.sequence_order
    RETURNING id INTO page2_id;
    
    -- Page 3: Account Selection
    INSERT INTO form_pages (form_definition_id, page_key, page_title, page_subtitle, sequence_order, is_optional, icon)
    VALUES (form_id, 'account-selection', 'Account Selection', 'Choose your account type and features', 3, false, 'credit-card')
    ON CONFLICT (form_definition_id, page_key) DO UPDATE SET
        page_title = EXCLUDED.page_title,
        sequence_order = EXCLUDED.sequence_order
    RETURNING id INTO page3_id;
    
    -- Page 4: Review & Submit
    INSERT INTO form_pages (form_definition_id, page_key, page_title, page_subtitle, sequence_order, is_optional, icon)
    VALUES (form_id, 'review-submit', 'Review & Submit', 'Review your application before submitting', 4, false, 'check-circle')
    ON CONFLICT (form_definition_id, page_key) DO UPDATE SET
        page_title = EXCLUDED.page_title,
        sequence_order = EXCLUDED.sequence_order
    RETURNING id INTO page4_id;
    
    -- Add fields to Page 1: Personal Information
    INSERT INTO form_fields (page_id, field_key, field_type, label, placeholder, sequence_order, required, validation_rules, props)
    VALUES
        (page1_id, 'firstName', 'input', 'First Name', 'Enter first name', 1, true, '{"minLength": 2, "maxLength": 50}'::jsonb, '{"className": "col-md-4"}'::jsonb),
        (page1_id, 'middleName', 'input', 'Middle Name', 'Enter middle name (optional)', 2, false, '{"maxLength": 50}'::jsonb, '{"className": "col-md-4"}'::jsonb),
        (page1_id, 'lastName', 'input', 'Last Name', 'Enter last name', 3, true, '{"minLength": 2, "maxLength": 50}'::jsonb, '{"className": "col-md-4"}'::jsonb),
        (page1_id, 'dateOfBirth', 'datepicker', 'Date of Birth', 'Select date', 4, true, '{"max": "today"}'::jsonb, '{"className": "col-md-4"}'::jsonb),
        (page1_id, 'ssn', 'input', 'Social Security Number', 'XXX-XX-XXXX', 5, true, '{"pattern": "^\\d{3}-\\d{2}-\\d{4}$"}'::jsonb, '{"className": "col-md-4", "mask": "000-00-0000"}'::jsonb),
        (page1_id, 'phoneNumber', 'input', 'Phone Number', 'XXX-XXX-XXXX', 6, true, '{"pattern": "^\\d{3}-\\d{3}-\\d{4}$"}'::jsonb, '{"className": "col-md-4", "mask": "000-000-0000"}'::jsonb),
        (page1_id, 'email', 'input', 'Email Address', 'Enter email', 7, true, '{"type": "email"}'::jsonb, '{"className": "col-md-12"}'::jsonb)
    ON CONFLICT (page_id, field_key) DO UPDATE SET
        label = EXCLUDED.label,
        placeholder = EXCLUDED.placeholder,
        sequence_order = EXCLUDED.sequence_order;
    
    -- Add fields to Page 2: Address & Employment
    INSERT INTO form_fields (page_id, field_key, field_type, label, placeholder, sequence_order, required, validation_rules, field_options, props)
    VALUES
        (page2_id, 'streetAddress', 'input', 'Street Address', 'Enter street address', 1, true, '{"maxLength": 200}'::jsonb, NULL, '{"className": "col-md-12"}'::jsonb),
        (page2_id, 'city', 'input', 'City', 'Enter city', 2, true, '{"maxLength": 100}'::jsonb, NULL, '{"className": "col-md-4"}'::jsonb),
        (page2_id, 'state', 'select', 'State', 'Select state', 3, true, NULL, '[{"label": "California", "value": "CA"}, {"label": "New York", "value": "NY"}, {"label": "Texas", "value": "TX"}, {"label": "Florida", "value": "FL"}]'::jsonb, '{"className": "col-md-4"}'::jsonb),
        (page2_id, 'zipCode', 'input', 'ZIP Code', 'XXXXX', 4, true, '{"pattern": "^\\d{5}$"}'::jsonb, NULL, '{"className": "col-md-4", "mask": "00000"}'::jsonb),
        (page2_id, 'employmentStatus', 'select', 'Employment Status', 'Select status', 5, true, NULL, '[{"label": "Employed", "value": "Employed"}, {"label": "Self-Employed", "value": "Self-Employed"}, {"label": "Unemployed", "value": "Unemployed"}, {"label": "Retired", "value": "Retired"}]'::jsonb, '{"className": "col-md-6"}'::jsonb),
        (page2_id, 'annualIncome', 'input', 'Annual Income', 'Enter annual income', 6, true, '{"type": "number", "min": 0}'::jsonb, NULL, '{"className": "col-md-6", "addonLeft": "$"}'::jsonb)
    ON CONFLICT (page_id, field_key) DO UPDATE SET
        label = EXCLUDED.label,
        sequence_order = EXCLUDED.sequence_order;
    
    -- Add fields to Page 3: Account Selection
    INSERT INTO form_fields (page_id, field_key, field_type, label, placeholder, sequence_order, required, field_options, props)
    VALUES
        (page3_id, 'accountType', 'radio', 'Account Type', NULL, 1, true, '[{"label": "Checking Account", "value": "CHECKING"}, {"label": "Savings Account", "value": "SAVINGS"}, {"label": "Business Account", "value": "BUSINESS"}]'::jsonb, '{"className": "col-md-12"}'::jsonb),
        (page3_id, 'initialDeposit', 'input', 'Initial Deposit Amount', 'Enter initial deposit', 2, true, '[{"label": "$100 - $999", "value": "100-999"}, {"label": "$1,000 - $4,999", "value": "1000-4999"}, {"label": "$5,000+", "value": "5000+"}]'::jsonb, '{"className": "col-md-6", "type": "number", "min": 100, "addonLeft": "$"}'::jsonb),
        (page3_id, 'purposeOfAccount', 'textarea', 'Purpose of Account', 'Describe the purpose', 3, false, NULL, '{"className": "col-md-12", "rows": 3, "maxLength": 500}'::jsonb)
    ON CONFLICT (page_id, field_key) DO UPDATE SET
        label = EXCLUDED.label,
        sequence_order = EXCLUDED.sequence_order;
    
    -- Add fields to Page 4: Review & Submit
    INSERT INTO form_fields (page_id, field_key, field_type, label, placeholder, sequence_order, required, props)
    VALUES
        (page4_id, 'agreeToTerms', 'checkbox', 'I agree to the Terms and Conditions', NULL, 1, true, '{"className": "col-md-12", "description": "By checking this box, you agree to our terms of service and privacy policy"}'::jsonb),
        (page4_id, 'electronicSignature', 'input', 'Electronic Signature', 'Type your full name', 2, true, '{"className": "col-md-12", "description": "By typing your name, you are electronically signing this application"}'::jsonb)
    ON CONFLICT (page_id, field_key) DO UPDATE SET
        label = EXCLUDED.label,
        sequence_order = EXCLUDED.sequence_order;
    
    -- Create routes for Account Opening
    INSERT INTO form_routes (form_definition_id, from_page_id, to_page_id, route_type, priority, is_default)
    VALUES
        (form_id, page1_id, page2_id, 'NEXT', 1, true),
        (form_id, page2_id, page3_id, 'NEXT', 1, true),
        (form_id, page3_id, page4_id, 'NEXT', 1, true),
        (form_id, page2_id, page1_id, 'PREVIOUS', 1, true),
        (form_id, page3_id, page2_id, 'PREVIOUS', 1, true),
        (form_id, page4_id, page3_id, 'PREVIOUS', 1, true)
    ON CONFLICT DO NOTHING;
    
END $$;

-- =============================================================================
-- 2. PERSONAL LOAN FORM (5 pages)
-- =============================================================================

INSERT INTO form_definitions (form_type, form_name, description, application_type, product_code, is_multi_page, status, created_by, created_at, version)
VALUES (
    'PERSONAL_LOAN',
    'Personal Loan Application',
    'Multi-page form for personal loan applications',
    'personal-loan',
    'LOAN',
    true,
    'PUBLISHED',
    'superadmin',
    CURRENT_TIMESTAMP,
    1
)
ON CONFLICT (form_type) DO UPDATE SET
    form_name = EXCLUDED.form_name,
    is_multi_page = EXCLUDED.is_multi_page,
    status = EXCLUDED.status,
    updated_at = CURRENT_TIMESTAMP;

DO $$
DECLARE
    form_id BIGINT;
    page1_id BIGINT;
    page2_id BIGINT;
    page3_id BIGINT;
    page4_id BIGINT;
    page5_id BIGINT;
BEGIN
    SELECT id INTO form_id FROM form_definitions WHERE form_type = 'PERSONAL_LOAN';
    
    -- Pages for Personal Loan
    INSERT INTO form_pages (form_definition_id, page_key, page_title, page_subtitle, sequence_order, is_optional, icon)
    VALUES 
        (form_id, 'personal-info', 'Personal Information', 'Basic information about you', 1, false, 'person'),
        (form_id, 'loan-details', 'Loan Details', 'Tell us about your loan needs', 2, false, 'dollar-sign'),
        (form_id, 'financial-info', 'Financial Information', 'Your income and expenses', 3, false, 'bar-chart'),
        (form_id, 'employment', 'Employment Details', 'Information about your employment', 4, false, 'briefcase'),
        (form_id, 'review-submit', 'Review & Submit', 'Review and submit your application', 5, false, 'check-circle')
    ON CONFLICT (form_definition_id, page_key) DO UPDATE SET
        page_title = EXCLUDED.page_title,
        sequence_order = EXCLUDED.sequence_order
    RETURNING id INTO page1_id, page2_id, page3_id, page4_id, page5_id;
    
    -- Get page IDs
    SELECT id INTO page1_id FROM form_pages WHERE form_definition_id = form_id AND page_key = 'personal-info';
    SELECT id INTO page2_id FROM form_pages WHERE form_definition_id = form_id AND page_key = 'loan-details';
    SELECT id INTO page3_id FROM form_pages WHERE form_definition_id = form_id AND page_key = 'financial-info';
    SELECT id INTO page4_id FROM form_pages WHERE form_definition_id = form_id AND page_key = 'employment';
    SELECT id INTO page5_id FROM form_pages WHERE form_definition_id = form_id AND page_key = 'review-submit';
    
    -- Add fields (simplified for brevity)
    INSERT INTO form_fields (page_id, field_key, field_type, label, sequence_order, required, props)
    VALUES
        (page1_id, 'firstName', 'input', 'First Name', 1, true, '{"className": "col-md-6"}'::jsonb),
        (page1_id, 'lastName', 'input', 'Last Name', 2, true, '{"className": "col-md-6"}'::jsonb),
        (page1_id, 'email', 'input', 'Email', 3, true, '{"type": "email"}'::jsonb),
        (page2_id, 'loanAmount', 'input', 'Loan Amount', 1, true, '{"type": "number", "min": 1000, "max": 50000, "addonLeft": "$"}'::jsonb),
        (page2_id, 'loanPurpose', 'select', 'Loan Purpose', 2, true, NULL),
        (page3_id, 'monthlyIncome', 'input', 'Monthly Income', 1, true, '{"type": "number", "addonLeft": "$"}'::jsonb),
        (page4_id, 'employerName', 'input', 'Employer Name', 1, true, '{"className": "col-md-12"}'::jsonb),
        (page5_id, 'agreeToTerms', 'checkbox', 'I agree to the terms', 1, true, NULL),
        (page5_id, 'electronicSignature', 'input', 'Electronic Signature', 2, true, NULL)
    ON CONFLICT (page_id, field_key) DO UPDATE SET label = EXCLUDED.label;
    
    -- Create routes
    INSERT INTO form_routes (form_definition_id, from_page_id, to_page_id, route_type, priority, is_default)
    VALUES
        (form_id, page1_id, page2_id, 'NEXT', 1, true),
        (form_id, page2_id, page3_id, 'NEXT', 1, true),
        (form_id, page3_id, page4_id, 'NEXT', 1, true),
        (form_id, page4_id, page5_id, 'NEXT', 1, true),
        (form_id, page2_id, page1_id, 'PREVIOUS', 1, true),
        (form_id, page3_id, page2_id, 'PREVIOUS', 1, true),
        (form_id, page4_id, page3_id, 'PREVIOUS', 1, true),
        (form_id, page5_id, page4_id, 'PREVIOUS', 1, true)
    ON CONFLICT DO NOTHING;
END $$;

-- =============================================================================
-- 3. CREDIT CARD FORM (5 pages)
-- =============================================================================

INSERT INTO form_definitions (form_type, form_name, description, application_type, product_code, is_multi_page, status, created_by, created_at, version)
VALUES (
    'CREDIT_CARD',
    'Credit Card Application',
    'Multi-page form for credit card applications',
    'credit-card',
    'CREDIT_CARD',
    true,
    'PUBLISHED',
    'superadmin',
    CURRENT_TIMESTAMP,
    1
)
ON CONFLICT (form_type) DO UPDATE SET
    form_name = EXCLUDED.form_name,
    is_multi_page = EXCLUDED.is_multi_page,
    status = EXCLUDED.status,
    updated_at = CURRENT_TIMESTAMP;

DO $$
DECLARE
    form_id BIGINT;
    page1_id BIGINT;
    page2_id BIGINT;
    page3_id BIGINT;
    page4_id BIGINT;
    page5_id BIGINT;
BEGIN
    SELECT id INTO form_id FROM form_definitions WHERE form_type = 'CREDIT_CARD';
    
    -- Pages for Credit Card
    INSERT INTO form_pages (form_definition_id, page_key, page_title, page_subtitle, sequence_order, is_optional, icon)
    VALUES 
        (form_id, 'personal-info', 'Personal Information', 'Tell us about yourself', 1, false, 'person'),
        (form_id, 'address', 'Address Information', 'Where you live', 2, false, 'home'),
        (form_id, 'employment', 'Employment & Income', 'Your employment details', 3, false, 'briefcase'),
        (form_id, 'card-selection', 'Card Selection', 'Choose your credit card', 4, false, 'credit-card'),
        (form_id, 'review-submit', 'Review & Submit', 'Review and submit', 5, false, 'check-circle')
    ON CONFLICT (form_definition_id, page_key) DO UPDATE SET
        page_title = EXCLUDED.page_title,
        sequence_order = EXCLUDED.sequence_order;
    
    SELECT id INTO page1_id FROM form_pages WHERE form_definition_id = form_id AND page_key = 'personal-info';
    SELECT id INTO page2_id FROM form_pages WHERE form_definition_id = form_id AND page_key = 'address';
    SELECT id INTO page3_id FROM form_pages WHERE form_definition_id = form_id AND page_key = 'employment';
    SELECT id INTO page4_id FROM form_pages WHERE form_definition_id = form_id AND page_key = 'card-selection';
    SELECT id INTO page5_id FROM form_pages WHERE form_definition_id = form_id AND page_key = 'review-submit';
    
    -- Add fields
    INSERT INTO form_fields (page_id, field_key, field_type, label, sequence_order, required, props)
    VALUES
        (page1_id, 'firstName', 'input', 'First Name', 1, true, '{"className": "col-md-6"}'::jsonb),
        (page1_id, 'lastName', 'input', 'Last Name', 2, true, '{"className": "col-md-6"}'::jsonb),
        (page2_id, 'streetAddress', 'input', 'Street Address', 1, true, NULL),
        (page3_id, 'annualIncome', 'input', 'Annual Income', 1, true, '{"type": "number", "addonLeft": "$"}'::jsonb),
        (page4_id, 'cardType', 'radio', 'Card Type', 1, true, NULL),
        (page5_id, 'agreeToTerms', 'checkbox', 'I agree to the terms', 1, true, NULL)
    ON CONFLICT (page_id, field_key) DO UPDATE SET label = EXCLUDED.label;
    
    -- Create routes
    INSERT INTO form_routes (form_definition_id, from_page_id, to_page_id, route_type, priority, is_default)
    VALUES
        (form_id, page1_id, page2_id, 'NEXT', 1, true),
        (form_id, page2_id, page3_id, 'NEXT', 1, true),
        (form_id, page3_id, page4_id, 'NEXT', 1, true),
        (form_id, page4_id, page5_id, 'NEXT', 1, true),
        (form_id, page2_id, page1_id, 'PREVIOUS', 1, true),
        (form_id, page3_id, page2_id, 'PREVIOUS', 1, true),
        (form_id, page4_id, page3_id, 'PREVIOUS', 1, true),
        (form_id, page5_id, page4_id, 'PREVIOUS', 1, true)
    ON CONFLICT DO NOTHING;
END $$;

\echo 'Form definitions seeded successfully!';
\echo 'Created 3 multi-page forms:';
\echo '  1. Account Opening (4 pages)';
\echo '  2. Personal Loan (5 pages)';
\echo '  3. Credit Card (5 pages)';
