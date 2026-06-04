-- Optional seed for SUPER_ADMIN user should be managed via migration tooling in production.


-- seed_roles_and_super_admin.sql

-- Seed Roles
INSERT INTO roles (id, created_at, updated_at, deleted, name)
SELECT uuid_generate_v4(), NOW(), NOW(), FALSE, role_name
FROM (
    VALUES
        ('SUPER_ADMIN'),
        ('COMPANY_ADMIN'),
        ('EMPLOYEE'),
        ('DOCTOR')
) AS roles_to_create(role_name)
WHERE NOT EXISTS (
    SELECT 1
    FROM roles r
    WHERE r.name = roles_to_create.role_name
);

-- Seed Super Admin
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
    uuid_generate_v4(),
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
