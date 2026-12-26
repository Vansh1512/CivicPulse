
package com.civicpulse.risk.repository;

import com.civicpulse.risk.entity.RiskScoringRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RiskScoringRuleRepository
        extends JpaRepository<RiskScoringRule, String> {

    Optional<RiskScoringRule> findByActiveTrue();
}
