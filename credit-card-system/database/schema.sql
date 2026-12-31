-- ============================================================================
-- Credit Card Application System - MySQL 8.0 Schema
-- Hackathon Microservices Prototype (Database-per-Service Pattern)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. Customer Service Database
-- ----------------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS customer_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE customer_db;

CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL,
    phone VARCHAR(25) NOT NULL,
    date_of_birth DATE NOT NULL,
    address_line VARCHAR(200) NOT NULL,
    city VARCHAR(80) NOT NULL,
    state_code VARCHAR(40) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    employment_status VARCHAR(40) NOT NULL,
    employer_name VARCHAR(120),
    job_title VARCHAR(100),
    years_employed INT NOT NULL DEFAULT 0,
    annual_salary DECIMAL(15, 2) NOT NULL,
    existing_credit_card_count INT NOT NULL DEFAULT 0,
    identity_document_type VARCHAR(40) NOT NULL,
    identity_document_number VARCHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_customers_email UNIQUE (email),
    CONSTRAINT uk_customers_identity UNIQUE (identity_document_type, identity_document_number),
    CONSTRAINT chk_customers_salary CHECK (annual_salary >= 0),
    CONSTRAINT chk_customers_card_count CHECK (existing_credit_card_count >= 0),
    CONSTRAINT chk_customers_years_employed CHECK (years_employed >= 0)
) ENGINE=InnoDB;

CREATE INDEX idx_customers_id_doc ON customers (identity_document_number);

-- ----------------------------------------------------------------------------
-- 2. Credit Rating Service Database
-- ----------------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS credit_rating_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE credit_rating_db;

CREATE TABLE IF NOT EXISTS existing_credit_scores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    identity_document_type VARCHAR(40) NOT NULL,
    identity_document_number VARCHAR(64) NOT NULL,
    score INT NOT NULL,
    bureau_source VARCHAR(80) NOT NULL,
    recorded_date DATE NOT NULL,
    notes VARCHAR(255),
    CONSTRAINT uk_existing_score_doc UNIQUE (identity_document_type, identity_document_number)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS credit_rating_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT,
    customer_id BIGINT,
    identity_document_type VARCHAR(40) NOT NULL,
    identity_document_number VARCHAR(64) NOT NULL,
    annual_salary DECIMAL(15, 2) NOT NULL,
    existing_credit_card_count INT NOT NULL,
    score INT NOT NULL,
    score_source VARCHAR(40) NOT NULL,
    applied_rule VARCHAR(80) NOT NULL,
    matched_rules VARCHAR(500) NOT NULL,
    explanation VARCHAR(500) NOT NULL,
    evaluated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE INDEX idx_rating_records_app ON credit_rating_records (application_id);
CREATE INDEX idx_rating_records_customer ON credit_rating_records (customer_id);

-- ----------------------------------------------------------------------------
-- 3. Decision Service Database
-- ----------------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS decision_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE decision_db;

CREATE TABLE IF NOT EXISTS decision_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT,
    customer_id BIGINT,
    credit_score INT NOT NULL,
    decision_code VARCHAR(40) NOT NULL,
    decision_label VARCHAR(80) NOT NULL,
    credit_limit DECIMAL(15, 2),
    reason VARCHAR(500) NOT NULL,
    decided_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE INDEX idx_decision_records_app ON decision_records (application_id);

-- ----------------------------------------------------------------------------
-- 4. Application Service Database
-- ----------------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS application_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE application_db;

CREATE TABLE IF NOT EXISTS credit_card_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_number VARCHAR(40) NOT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(120) NOT NULL,
    customer_email VARCHAR(160) NOT NULL,
    employment_status VARCHAR(40) NOT NULL,
    employer_name VARCHAR(120),
    annual_salary DECIMAL(15, 2) NOT NULL,
    existing_credit_card_count INT NOT NULL,
    identity_document_type VARCHAR(40) NOT NULL,
    identity_document_number VARCHAR(64) NOT NULL,
    status VARCHAR(40) NOT NULL,
    credit_score INT,
    score_source VARCHAR(40),
    applied_rule VARCHAR(80),
    matched_rules VARCHAR(500),
    score_explanation VARCHAR(500),
    decision_code VARCHAR(40),
    decision_label VARCHAR(80),
    credit_limit DECIMAL(15, 2),
    decision_reason VARCHAR(500),
    demo_card_reference VARCHAR(64),
    card_workflow_stage VARCHAR(40) NOT NULL,
    demo_pin_changed BOOLEAN NOT NULL DEFAULT FALSE,
    card_issued_at TIMESTAMP NULL,
    card_dispatched_at TIMESTAMP NULL,
    card_activated_at TIMESTAMP NULL,
    pin_changed_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_application_number UNIQUE (application_number)
) ENGINE=InnoDB;

CREATE INDEX idx_applications_customer ON credit_card_applications (customer_id);
CREATE INDEX idx_applications_status ON credit_card_applications (status);
CREATE INDEX idx_applications_card_stage ON credit_card_applications (card_workflow_stage);

-- ----------------------------------------------------------------------------
-- 5. Audit Service Database
-- ----------------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS audit_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE audit_db;

CREATE TABLE IF NOT EXISTS audit_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id VARCHAR(40) NOT NULL,
    application_id BIGINT,
    application_number VARCHAR(40),
    customer_id BIGINT,
    event_type VARCHAR(60) NOT NULL,
    service_name VARCHAR(60) NOT NULL,
    summary VARCHAR(300) NOT NULL,
    details_json TEXT,
    actor VARCHAR(80) NOT NULL DEFAULT 'SYSTEM',
    occurred_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_audit_event_id UNIQUE (event_id)
) ENGINE=InnoDB;

CREATE INDEX idx_audit_application ON audit_events (application_id);
CREATE INDEX idx_audit_event_type ON audit_events (event_type);
CREATE INDEX idx_audit_occurred_at ON audit_events (occurred_at);
