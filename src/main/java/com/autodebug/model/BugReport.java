package com.autodebug.model;

import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Aggregated result of a full project scan.
 *
 * <p>Holds all detected {@link BugIssue}s together with scan metadata.
 * The report is built incrementally by the scanner and detectors, then
 * consumed by the UI and optionally serialised to JSON.
 */
public final class BugReport {

    private final String projectName;
    private final Path   projectRoot;
    private final Instant scannedAt;
    private final List<BugIssue> issues = new ArrayList<>();
    private final List<RepairChange> appliedChanges = new ArrayList<>();
    private Path repairedRoot = null;
    private int filesScanned = 0;
    private long scanDurationMs = 0;

    public BugReport(String projectName, Path projectRoot) {
        this.projectName = projectName;
        this.projectRoot = projectRoot;
        this.scannedAt   = Instant.now();
    }

    // ── Mutation ─────────────────────────────────────────────────────────────

    public void addIssue(BugIssue issue) { issues.add(issue); }
    public void addAppliedChange(RepairChange change) { appliedChanges.add(change); }
    public void setRepairedRoot(Path root) { this.repairedRoot = root; }
    public void setFilesScanned(int n)   { this.filesScanned = n; }
    public void setScanDurationMs(long ms) { this.scanDurationMs = ms; }

    // ── Queries ──────────────────────────────────────────────────────────────

    public List<BugIssue> getIssues() { return Collections.unmodifiableList(issues); }
    public List<RepairChange> getAppliedChanges() { return Collections.unmodifiableList(appliedChanges); }
    public Path getRepairedRoot() { return repairedRoot; }

    public Map<BugIssue.Severity, Long> countBySeverity() {
        return issues.stream()
                .collect(Collectors.groupingBy(BugIssue::getSeverity, Collectors.counting()));
    }

    public Map<BugIssue.Category, Long> countByCategory() {
        return issues.stream()
                .collect(Collectors.groupingBy(BugIssue::getCategory, Collectors.counting()));
    }

    public long countRepaired() {
        return issues.stream().filter(BugIssue::isRepaired).count();
    }

    public long countVerified() {
        return issues.stream().filter(BugIssue::isVerified).count();
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String  getProjectName()    { return projectName; }
    public Path    getProjectRoot()    { return projectRoot; }
    public Instant getScannedAt()      { return scannedAt; }
    public int     getFilesScanned()   { return filesScanned; }
    public long    getScanDurationMs() { return scanDurationMs; }
    public int     getTotalIssues()    { return issues.size(); }
}
