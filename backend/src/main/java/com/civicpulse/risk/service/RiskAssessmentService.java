
package com.civicpulse.risk.service;

import com.civicpulse.issue.entity.Issue;
import com.civicpulse.issue.repository.IssueRepository;
import com.civicpulse.risk.dto.request.RiskAssessmentRequest;
import com.civicpulse.risk.dto.response.RiskAssessmentResponse;
import com.civicpulse.risk.entity.RiskAssessment;
import com.civicpulse.risk.entity.RiskAssessmentFactor;
import com.civicpulse.risk.entity.RiskScoringRule;
import com.civicpulse.risk.enums.RiskFactor;
import com.civicpulse.risk.enums.RiskPriority;
import com.civicpulse.risk.repository.RiskAssessmentRepository;
import com.civicpulse.risk.repository.RiskScoringRuleRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class RiskAssessmentService {

    private final IssueRepository issueRepository;
    private final RiskAssessmentRepository assessmentRepository;
    private final RiskScoringRuleRepository ruleRepository;

    public RiskAssessmentService(
        IssueRepository issueRepository,
        RiskAssessmentRepository assessmentRepository,
        RiskScoringRuleRepository ruleRepository
    ) {
        this.issueRepository = issueRepository;
        this.assessmentRepository = assessmentRepository;
        this.ruleRepository = ruleRepository;
    }

    @Transactional
    public RiskAssessmentResponse assess(
        Long issueId,
        RiskAssessmentRequest request
    ) {
        Issue issue = issueRepository.findById(issueId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Issue not found."
            ));

        RiskScoringRule rule = ruleRepository.findByActiveTrue()
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No active risk scoring rule configured."
            ));

        List<RiskAssessmentFactor> factors = new ArrayList<>();

        BigDecimal totalScore = BigDecimal.ZERO;

        totalScore = addFactor(
            factors, totalScore, RiskFactor.SEVERITY,
            request.severity(), rule
        );

        totalScore = addFactor(
            factors, totalScore, RiskFactor.PUBLIC_IMPACT,
            request.publicImpact(), rule
        );

        totalScore = addFactor(
            factors, totalScore, RiskFactor.SAFETY_RISK,
            request.safetyRisk(), rule
        );

        totalScore = addFactor(
            factors, totalScore, RiskFactor.URGENCY,
            request.urgency(), rule
        );

        totalScore = addFactor(
            factors, totalScore, RiskFactor.PERSISTENCE,
            request.persistence(), rule
        );

        BigDecimal finalScore = totalScore.setScale(
            2, RoundingMode.HALF_UP
        );

        RiskPriority priority = determinePriority(finalScore, rule);

        RiskAssessment assessment = new RiskAssessment(
            issue,
            rule,
            finalScore,
            priority,
            request.assessmentNotes()
        );

        factors.forEach(assessment::addFactor);

        RiskAssessment saved = assessmentRepository.save(assessment);

        return toResponse(saved);
    }

    private BigDecimal addFactor(
        List<RiskAssessmentFactor> factors,
        BigDecimal total,
        RiskFactor factor,
        int score,
        RiskScoringRule rule
    ) {
        BigDecimal weight = rule.getWeightFor(factor.name());

        BigDecimal contribution = BigDecimal.valueOf(score)
            .multiply(weight)
            .multiply(BigDecimal.valueOf(20))
            .setScale(2, RoundingMode.HALF_UP);

        factors.add(new RiskAssessmentFactor(
            factor,
            (short) score,
            weight,
            contribution
        ));

        return total.add(contribution);
    }

    private RiskPriority determinePriority(
        BigDecimal score,
        RiskScoringRule rule
    ) {
        if (score.compareTo(rule.getLowMax()) <= 0) {
            return RiskPriority.LOW;
        }

        if (score.compareTo(rule.getMediumMax()) <= 0) {
            return RiskPriority.MEDIUM;
        }

        if (score.compareTo(rule.getHighMax()) <= 0) {
            return RiskPriority.HIGH;
        }

        return RiskPriority.CRITICAL;
    }

    @Transactional(readOnly = true)
    public RiskAssessmentResponse getById(Long assessmentId) {
        RiskAssessment assessment = assessmentRepository.findById(
            assessmentId
        ).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Risk assessment not found."
        ));

        return toResponse(assessment);
    }

    @Transactional(readOnly = true)
    public List<RiskAssessmentResponse> getByIssueId(Long issueId) {
        if (!issueRepository.existsById(issueId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Issue not found."
            );
        }

        return assessmentRepository
            .findByIssue_IdOrderByAssessedAtDesc(issueId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<RiskAssessmentResponse> getAll() {
        return assessmentRepository
            .findAllByOrderByAssessedAtDesc()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private RiskAssessmentResponse toResponse(
        RiskAssessment assessment
    ) {
        List<RiskAssessmentResponse.FactorResult> results =
            assessment.getFactors().stream()
                .map(factor ->
                    new RiskAssessmentResponse.FactorResult(
                        factor.getFactorName().name(),
                        factor.getFactorScore(),
                        factor.getFactorWeight(),
                        factor.getWeightedContribution()
                    )
                )
                .toList();

        return new RiskAssessmentResponse(
            assessment.getId(),
            assessment.getIssue().getId(),
            assessment.getIssue().getIssueNumber(),
            assessment.getRiskScore(),
            assessment.getPriority(),
            assessment.getScoringRule().getVersion(),
            assessment.getAssessmentNotes(),
            assessment.getAssessedAt(),
            results
        );
    }
}
