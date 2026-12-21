CREATE SEQUENCE issue_public_number_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE issues (
    id BIGSERIAL PRIMARY KEY,
    issue_number VARCHAR(32) NOT NULL UNIQUE,
    category VARCHAR(40) NOT NULL,
    title VARCHAR(120) NOT NULL,
    description TEXT NOT NULL,
    address VARCHAR(300) NOT NULL,
    latitude NUMERIC(10,7) NOT NULL,
    longitude NUMERIC(10,7) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    reported_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_issue_latitude CHECK (latitude BETWEEN -90 AND 90),
    CONSTRAINT chk_issue_longitude CHECK (longitude BETWEEN -180 AND 180)
);

CREATE INDEX idx_issues_reported_at ON issues(reported_at DESC);
CREATE INDEX idx_issues_category ON issues(category);
CREATE INDEX idx_issues_status ON issues(status);

CREATE TABLE issue_attachments (
    id BIGSERIAL PRIMARY KEY,
    issue_id BIGINT NOT NULL REFERENCES issues(id) ON DELETE CASCADE,
    original_file_name VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(255) NOT NULL UNIQUE,
    content_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_issue_attachments_issue_id ON issue_attachments(issue_id);
