
package com.civicpulse.risk.entity;

import com.civicpulse.issue.entity.Issue;
import com.civicpulse.risk.enums.RiskPriority;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "issue_risk_assessments")
public class RiskAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "issue_id", nullable = false)
    private Issue issue;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rule_version", nullable = false)
    private RiskScoringRule scoringRule;

    @Column(name = "risk_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal riskScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiskPriority priority;

    @Column(name = "assessment_notes", columnDefinition = "text")
    private String assessmentNotes;

    @Column(name = "assessed_at", nullable = false)
    private OffsetDateTime assessedAt = OffsetDateTime.now();

    @OneToMany(
        mappedBy = "assessment",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<RiskAssessmentFactor> factors = new ArrayList<>();

    protected RiskAssessment() {}

    public RiskAssessment(
        Issue issue,
        RiskScoringRule scoringRule,
        BigDecimal riskScore,
        RiskPriority priority,
        String assessmentNotes
    ) {
        this.issue = issue;
        this.scoringRule = scoringRule;
        this.riskScore = riskScore;
        this.priority = priority;
        this.assessmentNotes = assessmentNotes;
    }

    public void addFactor(RiskAssessmentFactor factor) {
        factors.add(factor);
        factor.setAssessment(this);
    }

    public Long getId() { return id; }
    public Issue getIssue() { return issue; }
    public RiskScoringRule getScoringRule() { return scoringRule; }
    public BigDecimal getRiskScore() { return riskScore; }
    public RiskPriority getPriority() { return priority; }
    public String getAssessmentNotes() { return assessmentNotes; }
    public OffsetDateTime getAssessedAt() { return assessedAt; }
    public List<RiskAssessmentFactor> getFactors() { return factors; }
}
