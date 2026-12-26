
package com.civicpulse.risk.repository;

import com.civicpulse.risk.entity.RiskAssessment;
import com.civicpulse.risk.enums.RiskPriority;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RiskAssessmentRepository
        extends JpaRepository<RiskAssessment, Long> {

    List<RiskAssessment> findByIssue_IdOrderByAssessedAtDesc(Long issueId);

    List<RiskAssessment> findByPriorityOrderByAssessedAtDesc(
        RiskPriority priority
    );

    List<RiskAssessment> findAllByOrderByAssessedAtDesc();
}
