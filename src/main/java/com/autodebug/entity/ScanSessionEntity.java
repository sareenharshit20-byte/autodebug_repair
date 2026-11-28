package com.autodebug.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Section D Part 5: Hibernate/JPA Entity representing a scan session.
 */
@Entity
@Table(name = "scan_sessions")
public class ScanSessionEntity {

    @Id
    @Column(name = "id", length = 64, nullable = false)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private ProjectEntity project;

    @Column(name = "scanned_at", nullable = false)
    private Instant scannedAt;

    @Column(name = "files_scanned", nullable = false)
    private int filesScanned;

    @Column(name = "scan_duration_ms", nullable = false)
    private long scanDurationMs;

    @Column(name = "total_issues", nullable = false)
    private int totalIssues;

    @Column(name = "repaired_root", length = 1024)
    private String repairedRoot;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BugIssueEntity> issues = new ArrayList<>();

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<RepairRecordEntity> repairRecords = new ArrayList<>();

    public ScanSessionEntity() {}

    public ScanSessionEntity(String id, ProjectEntity project, Instant scannedAt, int filesScanned,
                             long scanDurationMs, int totalIssues, String repairedRoot) {
        this.id = id;
        this.project = project;
        this.scannedAt = scannedAt != null ? scannedAt : Instant.now();
        this.filesScanned = filesScanned;
        this.scanDurationMs = scanDurationMs;
        this.totalIssues = totalIssues;
        this.repairedRoot = repairedRoot;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public ProjectEntity getProject() { return project; }
    public void setProject(ProjectEntity project) { this.project = project; }

    public Instant getScannedAt() { return scannedAt; }
    public void setScannedAt(Instant scannedAt) { this.scannedAt = scannedAt; }

    public int getFilesScanned() { return filesScanned; }
    public void setFilesScanned(int filesScanned) { this.filesScanned = filesScanned; }

    public long getScanDurationMs() { return scanDurationMs; }
    public void setScanDurationMs(long scanDurationMs) { this.scanDurationMs = scanDurationMs; }

    public int getTotalIssues() { return totalIssues; }
    public void setTotalIssues(int totalIssues) { this.totalIssues = totalIssues; }

    public String getRepairedRoot() { return repairedRoot; }
    public void setRepairedRoot(String repairedRoot) { this.repairedRoot = repairedRoot; }

    public List<BugIssueEntity> getIssues() { return issues; }
    public void setIssues(List<BugIssueEntity> issues) { this.issues = issues; }

    public List<RepairRecordEntity> getRepairRecords() { return repairRecords; }
    public void setRepairRecords(List<RepairRecordEntity> repairRecords) { this.repairRecords = repairRecords; }
}

