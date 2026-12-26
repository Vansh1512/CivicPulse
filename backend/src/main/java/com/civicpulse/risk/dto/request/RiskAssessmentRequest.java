
package com.civicpulse.risk.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record RiskAssessmentRequest(

    @Min(1) @Max(5)
    int severity,

    @Min(1) @Max(5)
    int publicImpact,

    @Min(1) @Max(5)
    int safetyRisk,

    @Min(1) @Max(5)
    int urgency,

    @Min(1) @Max(5)
    int persistence,

    @Size(max = 1000)
    String assessmentNotes

) {}
