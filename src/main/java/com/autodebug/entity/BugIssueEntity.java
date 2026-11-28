package com.autodebug.entity;

import com.autodebug.model.BugIssue;
import jakarta.persistence.*;
import java.time.Instant;

/**
 * Section D Part 5: Hibernate/JPA Entity representing a detected bug issue.
 */
@Entity
@Table(name = "bug_issues")
public class BugIssueEntity {

    @Id
    @Column(name = "id", length = 64, nullable = false)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private ScanSessionEntity session;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", length = 32, nullable = false)
    private BugIssue.Severity severity;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 64, nullable = false)
    private BugIssue.Category category;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", length = 32, nullable = false)
    private BugIssue.SourceType sourceType;

    @Column(name = "file_path", length = 1024, nullable = false)
    private String filePath;

    @Column(name = "line_number", nullable = false)
    private int lineNumber;

    @Column(name = "description", columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(name = "suggested_fix", columnDefinition = "TEXT")
    private String suggestedFix;

    @Column(name = "detected_at", nullable = false)
    private Instant detectedAt;

    @Column(name = "repaired", nullable = false)
    private boolean repaired;

    @Column(name = "verified", nullable = false)
    private boolean verified;

    public BugIssueEntity() {}

    public BugIssueEntity(String id, ScanSessionEntity session, BugIssue.Severity severity,
                          BugIssue.Category category, BugIssue.SourceType sourceType,
                          String filePath, int lineNumber, String description,
                          String suggestedFix, Instant detectedAt, boolean repaired, boolean verified) {
        this.id = id;
        this.session = session;
        this.severity = severity;
        this.category = category;
        this.sourceType = sourceType;
        this.filePath = filePath;
        this.lineNumber = lineNumber;
        this.description = description;
        this.suggestedFix = suggestedFix;
        this.detectedAt = detectedAt != null ? detectedAt : Instant.now();
        this.repaired = repaired;
        this.verified = verified;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public ScanSessionEntity getSession() { return session; }
    public void setSession(ScanSessionEntity session) { this.session = session; }

    public BugIssue.Severity getSeverity() { return severity; }
    public void setSeverity(BugIssue.Severity severity) { this.severity = severity; }

    public BugIssue.Category getCategory() { return category; }
    public void setCategory(BugIssue.Category category) { this.category = category; }

    public BugIssue.SourceType getSourceType() { return sourceType; }
    public void setSourceType(BugIssue.SourceType sourceType) { this.sourceType = sourceType; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public int getLineNumber() { return lineNumber; }
    public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSuggestedFix() { return suggestedFix; }
    public void setSuggestedFix(String suggestedFix) { this.suggestedFix = suggestedFix; }

    public Instant getDetectedAt() { return detectedAt; }
    public void setDetectedAt(Instant detectedAt) { this.detectedAt = detectedAt; }

    public boolean isRepaired() { return repaired; }
    public void setRepaired(boolean repaired) { this.repaired = repaired; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
}

