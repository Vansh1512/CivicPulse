
package com.civicpulse.risk.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "risk_scoring_rules")
public class RiskScoringRule {

    @Id
    private String version;

    @Column(name = "severity_weight", nullable = false, precision = 5, scale = 4)
    private BigDecimal severityWeight;

    @Column(name = "public_impact_weight", nullable = false, precision = 5, scale = 4)
    private BigDecimal publicImpactWeight;

    @Column(name = "safety_risk_weight", nullable = false, precision = 5, scale = 4)
    private BigDecimal safetyRiskWeight;

    @Column(name = "urgency_weight", nullable = false, precision = 5, scale = 4)
    private BigDecimal urgencyWeight;

    @Column(name = "persistence_weight", nullable = false, precision = 5, scale = 4)
    private BigDecimal persistenceWeight;

    @Column(name = "low_max", nullable = false)
    private BigDecimal lowMax;

    @Column(name = "medium_max", nullable = false)
    private BigDecimal mediumMax;

    @Column(name = "high_max", nullable = false)
    private BigDecimal highMax;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected RiskScoringRule() {}

    public BigDecimal getWeightFor(String factor) {
        return switch (factor) {
            case "SEVERITY" -> severityWeight;
            case "PUBLIC_IMPACT" -> publicImpactWeight;
            case "SAFETY_RISK" -> safetyRiskWeight;
            case "URGENCY" -> urgencyWeight;
            case "PERSISTENCE" -> persistenceWeight;
            default -> throw new IllegalArgumentException(
                "Unknown risk factor: " + factor
            );
        };
    }

    public String getVersion() { return version; }
    public BigDecimal getLowMax() { return lowMax; }
    public BigDecimal getMediumMax() { return mediumMax; }
    public BigDecimal getHighMax() { return highMax; }
    public boolean isActive() { return active; }
}
