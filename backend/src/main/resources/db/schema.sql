CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS companies (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    name VARCHAR(255) NOT NULL,
    registration_number VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(255) NOT NULL,
    address TEXT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS roles (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    name VARCHAR(64) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    company_id UUID REFERENCES companies(id),
    role_id UUID NOT NULL REFERENCES roles(id),
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    approved BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS insurance_packages (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    company_id UUID NOT NULL REFERENCES companies(id),
    package_name VARCHAR(255) NOT NULL,
    package_description TEXT NOT NULL,
    total_coverage_amount NUMERIC(19,2) NOT NULL,
    valid_from DATE NOT NULL,
    valid_to DATE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS employees (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    user_id UUID NOT NULL UNIQUE REFERENCES users(id),
    company_id UUID NOT NULL REFERENCES companies(id),
    insurance_package_id UUID NOT NULL REFERENCES insurance_packages(id),
    employee_id VARCHAR(255) UNIQUE NOT NULL,
    insurance_id VARCHAR(255) UNIQUE NOT NULL,
    date_of_joining DATE NOT NULL,
    date_of_retirement DATE
);

CREATE TABLE IF NOT EXISTS doctors (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    user_id UUID NOT NULL UNIQUE REFERENCES users(id),
    company_id UUID REFERENCES companies(id),
    hospital_name VARCHAR(255) NOT NULL,
    license_number VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS employee_insurance (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    employee_id UUID NOT NULL UNIQUE REFERENCES employees(id),
    total_coverage NUMERIC(19,2) NOT NULL,
    used_coverage NUMERIC(19,2) NOT NULL,
    remaining_coverage NUMERIC(19,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS emergency_addresses (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    employee_id UUID NOT NULL UNIQUE REFERENCES employees(id),
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    city VARCHAR(255) NOT NULL,
    state VARCHAR(255) NOT NULL,
    country VARCHAR(255) NOT NULL,
    postal_code VARCHAR(32) NOT NULL,
    emergency_contact_name VARCHAR(255) NOT NULL,
    emergency_contact_number VARCHAR(64) NOT NULL
);

CREATE TABLE IF NOT EXISTS expense_claims (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    employee_id UUID NOT NULL REFERENCES employees(id),
    doctor_id UUID NOT NULL REFERENCES doctors(id),
    company_id UUID NOT NULL REFERENCES companies(id),
    hospital_name VARCHAR(255) NOT NULL,
    treatment_description TEXT NOT NULL,
    expense_amount NUMERIC(19,2) NOT NULL,
    expense_date DATE NOT NULL,
    notes TEXT,
    status VARCHAR(64) NOT NULL,
    approved_by UUID REFERENCES users(id),
    remarks TEXT,
    approved_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS approvals (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    claim_id UUID NOT NULL UNIQUE REFERENCES expense_claims(id),
    actioned_by UUID NOT NULL REFERENCES users(id),
    action VARCHAR(32) NOT NULL,
    remarks TEXT
);

CREATE TABLE IF NOT EXISTS health_cards (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    employee_id UUID NOT NULL UNIQUE REFERENCES employees(id),
    s3_key VARCHAR(1000) NOT NULL,
    s3_url VARCHAR(1000) NOT NULL,
    uploaded_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    actor VARCHAR(255) NOT NULL,
    action VARCHAR(255) NOT NULL,
    entity_type VARCHAR(255) NOT NULL,
    entity_id VARCHAR(255) NOT NULL,
    metadata TEXT
);

