package com.autodebug.repository;

import com.autodebug.entity.BugIssueEntity;
import com.autodebug.model.BugIssue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Section D Part 5: Spring Data JPA Repository for {@link BugIssueEntity}.
 */
@Repository
public interface BugIssueRepository extends JpaRepository<BugIssueEntity, String> {

    List<BugIssueEntity> findBySessionIdOrderByLineNumberAsc(String sessionId);

    List<BugIssueEntity> findBySessionIdAndSeverity(String sessionId, BugIssue.Severity severity);

    List<BugIssueEntity> findBySessionIdAndCategory(String sessionId, BugIssue.Category category);
}

