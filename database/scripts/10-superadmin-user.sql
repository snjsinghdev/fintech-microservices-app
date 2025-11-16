-- Create SUPERADMIN user for Form Builder testing
-- This script creates a test superadmin user with full permissions

\c auth_db;

-- Ensure SUPERADMIN role exists
INSERT INTO roles (name, description) VALUES
('SUPERADMIN', 'Super Administrator with full access to all features including Form Builder')
ON CONFLICT (name) DO NOTHING;

-- Insert superadmin user into users table
-- Password: SuperAdmin@123 (BCrypt hashed)
DO $$
DECLARE
    admin_role_id BIGINT;
    existing_user_id BIGINT;
BEGIN
    -- Get the ADMIN or SUPERADMIN role_id
    SELECT id INTO admin_role_id FROM roles WHERE name IN ('SUPERADMIN', 'ADMIN') ORDER BY name LIMIT 1;
    
    -- Check if user already exists
    SELECT id INTO existing_user_id FROM users WHERE username = 'superadmin';
    
    IF existing_user_id IS NULL THEN
        -- Insert new superadmin user
        INSERT INTO users (username, email, password_hash, first_name, last_name, role_id, is_active, created_at, updated_at)
        VALUES (
            'superadmin',
            'superadmin@fintech.com',
            '$2a$10$dXJ3SW6G7P5moOBVlOgpCeO1SbIRx3pOTkNm1h.dLkNpGKXXuqx1C', -- SuperAdmin@123
            'Super',
            'Admin',
            admin_role_id,
            true,
            CURRENT_TIMESTAMP,
            CURRENT_TIMESTAMP
        );
    ELSE
        -- Update existing user
        UPDATE users SET
            email = 'superadmin@fintech.com',
            password_hash = '$2a$10$dXJ3SW6G7P5moOBVlOgpCeO1SbIRx3pOTkNm1h.dLkNpGKXXuqx1C',
            first_name = 'Super',
            last_name = 'Admin',
            role_id = admin_role_id,
            is_active = true,
            updated_at = CURRENT_TIMESTAMP
        WHERE id = existing_user_id;
    END IF;
END $$;

-- Add superadmin to form_admin_roles table
\c formconfig_db;

INSERT INTO form_admin_roles (username, role, permissions, is_active, created_at, updated_at)
VALUES (
    'superadmin',
    'SUPERADMIN',
    '{"all": true, "create_forms": true, "edit_forms": true, "delete_forms": true, "publish_forms": true, "manage_users": true}'::jsonb,
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
)
ON CONFLICT (username) DO UPDATE SET
    role = EXCLUDED.role,
    permissions = EXCLUDED.permissions,
    is_active = EXCLUDED.is_active,
    updated_at = CURRENT_TIMESTAMP;

-- Create additional test users
INSERT INTO form_admin_roles (username, role, permissions, is_active, created_at, updated_at)
VALUES 
    ('admin', 'ADMIN', '{"create_forms": true, "edit_forms": true, "view_forms": true}'::jsonb, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('viewer', 'VIEWER', '{"view_forms": true}'::jsonb, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (username) DO UPDATE SET
    role = EXCLUDED.role,
    permissions = EXCLUDED.permissions,
    is_active = EXCLUDED.is_active,
    updated_at = CURRENT_TIMESTAMP;

-- Verify
SELECT username, role, permissions, is_active FROM form_admin_roles;

-- Print success message
\echo 'Superadmin user created successfully!'
\echo 'Username: superadmin'
\echo 'Password: SuperAdmin@123'
\echo 'Email: superadmin@fintech.com'
\echo 'Roles: SUPERADMIN, ADMIN'
