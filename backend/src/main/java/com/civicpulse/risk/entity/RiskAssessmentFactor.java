
package com.civicpulse.risk.entity;

import com.civicpulse.risk.enums.RiskFactor;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "risk_assessment_factors")
public class RiskAssessmentFactor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assessment_id", nullable = false)
    private RiskAssessment assessment;

    @Enumerated(EnumType.STRING)
    @Column(name = "factor_name", nullable = false, length = 30)
    private RiskFactor factorName;

    @Column(name = "factor_score", nullable = false)
    private Short factorScore;

    @Column(name = "factor_weight", nullable = false, precision = 5, scale = 4)
    private BigDecimal factorWeight;

    @Column(name = "weighted_contribution", nullable = false, precision = 6, scale = 2)
    private BigDecimal weightedContribution;

    protected RiskAssessmentFactor() {}

    public RiskAssessmentFactor(
        RiskFactor factorName,
        short factorScore,
        BigDecimal factorWeight,
        BigDecimal weightedContribution
    ) {
        this.factorName = factorName;
        this.factorScore = factorScore;
        this.factorWeight = factorWeight;
        this.weightedContribution = weightedContribution;
    }

    void setAssessment(RiskAssessment assessment) {
        this.assessment = assessment;
    }

    public RiskFactor getFactorName() { return factorName; }
    public Short getFactorScore() { return factorScore; }
    public BigDecimal getFactorWeight() { return factorWeight; }
    public BigDecimal getWeightedContribution() {
        return weightedContribution;
    }
}
