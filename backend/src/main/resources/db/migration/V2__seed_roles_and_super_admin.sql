-- Seed roles with deterministic IDs so migration can be re-run safely.
INSERT INTO roles (id, created_at, updated_at, deleted, name) VALUES
    ('11111111-1111-1111-1111-111111111111', NOW(), NOW(), FALSE, 'SUPER_ADMIN'),
    ('22222222-2222-2222-2222-222222222222', NOW(), NOW(), FALSE, 'COMPANY_ADMIN'),
    ('33333333-3333-3333-3333-333333333333', NOW(), NOW(), FALSE, 'EMPLOYEE'),
    ('44444444-4444-4444-4444-444444444444', NOW(), NOW(), FALSE, 'DOCTOR')
ON CONFLICT (name) DO NOTHING;

INSERT INTO users (
    id,
    created_at,
    updated_at,
    deleted,
    company_id,
    role_id,
    first_name,
    last_name,
    email,
    password,
    phone,
    active,
    approved
)
SELECT
    '55555555-5555-5555-5555-555555555555',
    NOW(),
    NOW(),
    FALSE,
    NULL,
    r.id,
    'Super',
    'Admin',
    'superadmin@medicover365.com',
    '$2a$10$hashedPasswordHere',
    '9999999999',
    TRUE,
    TRUE
FROM roles r
WHERE r.name = 'SUPER_ADMIN'
  AND NOT EXISTS (
        SELECT 1
        FROM users
        WHERE email = 'superadmin@medicover365.com'
  );
