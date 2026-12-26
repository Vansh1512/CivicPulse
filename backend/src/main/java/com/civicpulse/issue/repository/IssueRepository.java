
package com.civicpulse.issue.repository;

import com.civicpulse.issue.entity.Issue;
import com.civicpulse.issue.entity.IssueCategory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IssueRepository extends JpaRepository<Issue, Long> {

    Optional<Issue> findByIssueNumber(String issueNumber);

    List<Issue> findAllByOrderByReportedAtDesc();

    List<Issue> findByCategoryOrderByReportedAtDesc(
            IssueCategory category
    );

    // Fetch issues belonging to a particular citizen
    List<Issue> findByReportedBy_IdOrderByReportedAtDesc(
            Long userId
    );
}
