package com.civicpulse.issue.dto;

import com.civicpulse.issue.entity.IssueCategory;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record IssueCreateRequest(
    @NotNull IssueCategory category,
    @NotBlank @Size(max=120) String title,
    @NotBlank @Size(max=4000) String description,
    @NotBlank @Size(max=300) String address,
    @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") BigDecimal latitude,
    @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") BigDecimal longitude
) {}
