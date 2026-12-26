
package com.civicpulse.risk.controller;

import com.civicpulse.risk.dto.request.RiskAssessmentRequest;
import com.civicpulse.risk.dto.response.RiskAssessmentResponse;
import com.civicpulse.risk.service.RiskAssessmentService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/risk-assessments")
@Validated
public class RiskAssessmentController {

    private final RiskAssessmentService riskAssessmentService;

    public RiskAssessmentController(
        RiskAssessmentService riskAssessmentService
    ) {
        this.riskAssessmentService = riskAssessmentService;
    }

    @PostMapping("/issues/{issueId}")
    @ResponseStatus(HttpStatus.CREATED)
    public RiskAssessmentResponse assessIssue(
        @PathVariable @Positive Long issueId,
        @Valid @RequestBody RiskAssessmentRequest request
    ) {
        return riskAssessmentService.assess(issueId, request);
    }

    @GetMapping("/{assessmentId}")
    public RiskAssessmentResponse getAssessment(
        @PathVariable @Positive Long assessmentId
    ) {
        return riskAssessmentService.getById(assessmentId);
    }

    @GetMapping("/issues/{issueId}")
    public List<RiskAssessmentResponse> getAssessmentsByIssue(
        @PathVariable @Positive Long issueId
    ) {
        return riskAssessmentService.getByIssueId(issueId);
    }

    @GetMapping
    public List<RiskAssessmentResponse> getAllAssessments() {
        return riskAssessmentService.getAll();
    }
}
