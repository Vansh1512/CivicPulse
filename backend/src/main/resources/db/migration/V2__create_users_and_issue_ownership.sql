CREATE TABLE users (
 id BIGSERIAL PRIMARY KEY, full_name VARCHAR(120) NOT NULL, email VARCHAR(180) NOT NULL UNIQUE, phone VARCHAR(20) NOT NULL, password_hash VARCHAR(100) NOT NULL, role VARCHAR(30) NOT NULL, department_name VARCHAR(120), created_by_user_id BIGINT REFERENCES users(id), active BOOLEAN NOT NULL DEFAULT TRUE, created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT chk_user_role CHECK (role IN ('CITIZEN','MUNICIPAL_ADMIN','DEPARTMENT_OFFICER','FIELD_WORKER'))
);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_created_by ON users(created_by_user_id);
ALTER TABLE issues ADD COLUMN reported_by_user_id BIGINT REFERENCES users(id);
CREATE INDEX idx_issues_reported_by ON issues(reported_by_user_id);
