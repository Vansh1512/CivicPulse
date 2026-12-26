
package com.civicpulse.risk.dto.response;

import com.civicpulse.risk.enums.RiskPriority;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record RiskAssessmentResponse(
    Long assessmentId,
    Long issueId,
    String issueNumber,
    BigDecimal riskScore,
    RiskPriority priority,
    String ruleVersion,
    String assessmentNotes,
    OffsetDateTime assessedAt,
    List<FactorResult> factors
) {
    public record FactorResult(
        String factorName,
        int score,
        BigDecimal weight,
        BigDecimal weightedContribution
    ) {}
}
