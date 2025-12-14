-- Create Company table
CREATE TABLE company (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR NOT NULL,
    cnpj VARCHAR NOT NULL UNIQUE,
    corporate_name VARCHAR,
    email VARCHAR,
    phone VARCHAR,
    website VARCHAR,
    address VARCHAR,
    address_number VARCHAR,
    address_complement VARCHAR,
    neighborhood VARCHAR,
    city VARCHAR,
    state VARCHAR,
    zip_code VARCHAR,
    country VARCHAR,
    description TEXT,
    logo VARCHAR,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create User table (without invitation_id foreign key first)
CREATE TABLE "user" (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR NOT NULL,
    email VARCHAR NOT NULL UNIQUE,
    password VARCHAR NOT NULL,
    profile_photo VARCHAR,
    reset_password_token VARCHAR,
    reset_password_expires TIMESTAMP,
    refresh_token TEXT,
    cpf VARCHAR,
    rg VARCHAR,
    birth_date DATE,
    gender VARCHAR,
    marital_status VARCHAR,
    phone VARCHAR,
    mobile_phone VARCHAR,
    address VARCHAR,
    address_number VARCHAR,
    address_complement VARCHAR,
    neighborhood VARCHAR,
    city VARCHAR,
    state VARCHAR,
    zip_code VARCHAR,
    country VARCHAR,
    employee_id VARCHAR,
    department VARCHAR,
    position VARCHAR,
    hire_date DATE,
    salary NUMERIC(10, 2),
    work_schedule VARCHAR,
    employment_type VARCHAR,
    direct_supervisor VARCHAR,
    bank_name VARCHAR,
    bank_account VARCHAR,
    bank_agency VARCHAR,
    bank_account_type VARCHAR,
    pix VARCHAR,
    emergency_contact_name VARCHAR,
    emergency_contact_phone VARCHAR,
    emergency_contact_relationship VARCHAR,
    education TEXT,
    notes TEXT,
    is_active BOOLEAN NOT NULL DEFAULT false,
    is_approved BOOLEAN NOT NULL DEFAULT false,
    role VARCHAR NOT NULL DEFAULT 'EMPLOYEE',
    invitation_code VARCHAR,
    company_id BIGINT,
    invitation_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_company FOREIGN KEY (company_id) REFERENCES company(id) ON DELETE SET NULL
);

-- Create Invitation table
CREATE TABLE invitation (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR NOT NULL UNIQUE,
    email VARCHAR NOT NULL,
    name VARCHAR,
    position VARCHAR,
    department VARCHAR,
    is_used BOOLEAN NOT NULL DEFAULT false,
    used_at TIMESTAMP,
    expires_at TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    company_id BIGINT NOT NULL,
    created_by_id BIGINT NOT NULL,
    used_by_id BIGINT,
    CONSTRAINT fk_invitation_company FOREIGN KEY (company_id) REFERENCES company(id) ON DELETE CASCADE,
    CONSTRAINT fk_invitation_created_by FOREIGN KEY (created_by_id) REFERENCES "user"(id) ON DELETE CASCADE,
    CONSTRAINT fk_invitation_used_by FOREIGN KEY (used_by_id) REFERENCES "user"(id) ON DELETE SET NULL
);

-- Add invitation_id foreign key to user table
ALTER TABLE "user" ADD CONSTRAINT fk_user_invitation FOREIGN KEY (invitation_id) REFERENCES invitation(id) ON DELETE SET NULL;

-- Create UserCheckIn table
CREATE TABLE user_check_in (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    check_in TIMESTAMP NOT NULL,
    check_out TIMESTAMP,
    check_in_photo VARCHAR,
    check_out_photo VARCHAR,
    latitude NUMERIC(10, 7),
    longitude NUMERIC(10, 7),
    check_in_location TEXT,
    out_latitude NUMERIC(10, 7),
    out_longitude NUMERIC(10, 7),
    check_out_location TEXT,
    is_manual BOOLEAN NOT NULL DEFAULT false,
    reason TEXT,
    status VARCHAR NOT NULL DEFAULT 'APPROVED',
    approved_by BIGINT,
    approval_date TIMESTAMP,
    rejection_reason TEXT,
    CONSTRAINT fk_checkin_user FOREIGN KEY (user_id) REFERENCES "user"(id) ON DELETE CASCADE,
    CONSTRAINT fk_checkin_approver FOREIGN KEY (approved_by) REFERENCES "user"(id) ON DELETE SET NULL
);

-- Create UserMovementHistory table
CREATE TABLE user_movement_history (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    field_name VARCHAR NOT NULL,
    old_value TEXT,
    new_value TEXT,
    diff TEXT,
    changed_by_id BIGINT NOT NULL,
    justification TEXT,
    ip_address VARCHAR,
    user_agent TEXT,
    company_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_user FOREIGN KEY (user_id) REFERENCES "user"(id) ON DELETE CASCADE,
    CONSTRAINT fk_history_changed_by FOREIGN KEY (changed_by_id) REFERENCES "user"(id) ON DELETE CASCADE,
    CONSTRAINT fk_history_company FOREIGN KEY (company_id) REFERENCES company(id) ON DELETE CASCADE
);

-- Create AuditConfiguration table
CREATE TABLE audit_configuration (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL UNIQUE,
    require_justification BOOLEAN NOT NULL DEFAULT false,
    is_enabled BOOLEAN NOT NULL DEFAULT true,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_config_company FOREIGN KEY (company_id) REFERENCES company(id) ON DELETE CASCADE
);

-- Create audit_configuration_tracked_fields table (for @ElementCollection)
CREATE TABLE audit_configuration_tracked_fields (
    audit_configuration_id BIGINT NOT NULL,
    field_name VARCHAR NOT NULL,
    CONSTRAINT fk_tracked_fields_config FOREIGN KEY (audit_configuration_id) REFERENCES audit_configuration(id) ON DELETE CASCADE,
    PRIMARY KEY (audit_configuration_id, field_name)
);

-- Create indexes
CREATE INDEX idx_user_email ON "user"(email);
CREATE INDEX idx_user_company_id ON "user"(company_id);
CREATE INDEX idx_user_invitation_id ON "user"(invitation_id);
CREATE INDEX idx_user_role ON "user"(role);
CREATE INDEX idx_user_is_approved ON "user"(is_approved);
CREATE INDEX idx_user_is_active ON "user"(is_active);
CREATE INDEX idx_user_reset_password_token ON "user"(reset_password_token);

CREATE INDEX idx_invitation_code ON invitation(code);
CREATE INDEX idx_invitation_email ON invitation(email);
CREATE INDEX idx_invitation_company_id ON invitation(company_id);
CREATE INDEX idx_invitation_created_by_id ON invitation(created_by_id);
CREATE INDEX idx_invitation_used_by_id ON invitation(used_by_id);
CREATE INDEX idx_invitation_is_used ON invitation(is_used);
CREATE INDEX idx_invitation_is_active ON invitation(is_active);

CREATE INDEX idx_checkin_user_id ON user_check_in(user_id);
CREATE INDEX idx_checkin_check_out ON user_check_in(check_out);
CREATE INDEX idx_checkin_status ON user_check_in(status);
CREATE INDEX idx_checkin_is_manual ON user_check_in(is_manual);
CREATE INDEX idx_checkin_approved_by ON user_check_in(approved_by);

CREATE INDEX idx_history_user_id ON user_movement_history(user_id);
CREATE INDEX idx_history_company_id ON user_movement_history(company_id);
CREATE INDEX idx_history_changed_by_id ON user_movement_history(changed_by_id);
CREATE INDEX idx_history_field_name ON user_movement_history(field_name);
CREATE INDEX idx_history_created_at ON user_movement_history(created_at);

CREATE INDEX idx_audit_config_company_id ON audit_configuration(company_id);
