
CREATE TABLE risk_scoring_rules (
    version VARCHAR(30) PRIMARY KEY,
    severity_weight NUMERIC(5,4) NOT NULL,
    public_impact_weight NUMERIC(5,4) NOT NULL,
    safety_risk_weight NUMERIC(5,4) NOT NULL,
    urgency_weight NUMERIC(5,4) NOT NULL,
    persistence_weight NUMERIC(5,4) NOT NULL,
    low_max NUMERIC(5,2) NOT NULL DEFAULT 24.99,
    medium_max NUMERIC(5,2) NOT NULL DEFAULT 49.99,
    high_max NUMERIC(5,2) NOT NULL DEFAULT 74.99,
    active BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_risk_weights_positive CHECK (
        severity_weight > 0 AND
        public_impact_weight > 0 AND
        safety_risk_weight > 0 AND
        urgency_weight > 0 AND
        persistence_weight > 0
    ),
    CONSTRAINT chk_risk_weights_sum CHECK (
        severity_weight + public_impact_weight +
        safety_risk_weight + urgency_weight +
        persistence_weight = 1.0000
    ),
    CONSTRAINT chk_risk_thresholds CHECK (
        low_max >= 0 AND
        medium_max > low_max AND
        high_max > medium_max AND
        high_max < 100
    )
);

CREATE UNIQUE INDEX uq_one_active_risk_rule
ON risk_scoring_rules(active)
WHERE active = TRUE;

INSERT INTO risk_scoring_rules (
    version,
    severity_weight,
    public_impact_weight,
    safety_risk_weight,
    urgency_weight,
    persistence_weight,
    active
) VALUES (
    '1.0',
    0.2500,
    0.2500,
    0.2500,
    0.1500,
    0.1000,
    TRUE
);

CREATE TABLE issue_risk_assessments (
    id BIGSERIAL PRIMARY KEY,
    issue_id BIGINT NOT NULL REFERENCES issues(id) ON DELETE RESTRICT,
    rule_version VARCHAR(30) NOT NULL
        REFERENCES risk_scoring_rules(version) ON DELETE RESTRICT,
    risk_score NUMERIC(5,2) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    assessment_notes TEXT,
    assessed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_risk_score CHECK (
        risk_score BETWEEN 0 AND 100
    ),
    CONSTRAINT chk_risk_priority CHECK (
        priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')
    )
);

CREATE INDEX idx_risk_assessments_issue
ON issue_risk_assessments(issue_id, assessed_at DESC);

CREATE INDEX idx_risk_assessments_priority
ON issue_risk_assessments(priority);

CREATE TABLE risk_assessment_factors (
    id BIGSERIAL PRIMARY KEY,
    assessment_id BIGINT NOT NULL
        REFERENCES issue_risk_assessments(id) ON DELETE CASCADE,
    factor_name VARCHAR(30) NOT NULL,
    factor_score SMALLINT NOT NULL,
    factor_weight NUMERIC(5,4) NOT NULL,
    weighted_contribution NUMERIC(6,2) NOT NULL,

    CONSTRAINT chk_factor_score CHECK (
        factor_score BETWEEN 1 AND 5
    ),
    CONSTRAINT chk_factor_weight CHECK (
        factor_weight > 0 AND factor_weight <= 1
    ),
    CONSTRAINT chk_weighted_contribution CHECK (
        weighted_contribution BETWEEN 0 AND 100
    ),
    CONSTRAINT chk_factor_name CHECK (
        factor_name IN (
            'SEVERITY',
            'PUBLIC_IMPACT',
            'SAFETY_RISK',
            'URGENCY',
            'PERSISTENCE'
        )
    ),
    CONSTRAINT uq_assessment_factor
        UNIQUE (assessment_id, factor_name)
);

CREATE INDEX idx_risk_factors_assessment
ON risk_assessment_factors(assessment_id);
