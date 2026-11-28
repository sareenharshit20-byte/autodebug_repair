package com.autodebug;

import com.autodebug.model.BugIssue;
import com.autodebug.model.BugReport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the core domain model: {@link BugIssue} and {@link BugReport}.
 *
 * <p>These tests are lightweight and do not require file system access or UI
 * components. They verify that the model correctly accumulates issues and
 * produces accurate summary statistics.
 */
@DisplayName("BugReport and BugIssue — domain model tests")
class BugReportTest {

    private BugReport report;

    @BeforeEach
    void setUp() {
        report = new BugReport("test-project", Paths.get("/tmp/test-project"));
    }

    // ── BugIssue ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("BugIssue — fields are stored correctly")
    void bugIssueFieldsAreStored() {
        BugIssue issue = new BugIssue(
                BugIssue.Severity.CRITICAL,
                BugIssue.Category.NULL_POINTER,
                "/src/Foo.java",
                42,
                "Possible NPE",
                "Add null check"
        );

        assertEquals(BugIssue.Severity.CRITICAL, issue.getSeverity());
        assertEquals(BugIssue.Category.NULL_POINTER, issue.getCategory());
        assertEquals("/src/Foo.java", issue.getFilePath());
        assertEquals(42, issue.getLineNumber());
        assertEquals("Possible NPE", issue.getDescription());
        assertEquals("Add null check", issue.getSuggestedFix());
        assertNotNull(issue.getId());
        assertNotNull(issue.getDetectedAt());
        assertFalse(issue.isRepaired(), "Should not be repaired on construction");
    }

    @Test
    @DisplayName("BugIssue — verified flag can be toggled")
    void bugIssueVerifiedToggle() {
        BugIssue issue = new BugIssue(BugIssue.Severity.LOW, BugIssue.Category.STYLE,
                "/src/A.java", 1, "desc", "fix");
        assertFalse(issue.isVerified());
        issue.setVerified(true);
        assertTrue(issue.isVerified());
    }

    @Test
    @DisplayName("BugReport — countVerified only counts verified issues")
    void reportCountVerified() {
        BugIssue a = makeIssue(BugIssue.Severity.HIGH);
        BugIssue b = makeIssue(BugIssue.Severity.LOW);
        b.setRepaired(true);
        b.setVerified(true);
        report.addIssue(a);
        report.addIssue(b);

        assertEquals(1L, report.countRepaired());
        assertEquals(1L, report.countVerified());
    }

    @Test
    @DisplayName("BugIssue — repaired flag can be toggled")
    void bugIssueRepairedToggle() {
        BugIssue issue = new BugIssue(BugIssue.Severity.LOW, BugIssue.Category.STYLE,
                "/src/A.java", 1, "desc", "fix");
        assertFalse(issue.isRepaired());
        issue.setRepaired(true);
        assertTrue(issue.isRepaired());
    }

    @Test
    @DisplayName("BugIssue — each instance has a unique ID")
    void bugIssueUniqueIds() {
        BugIssue a = new BugIssue(BugIssue.Severity.HIGH, BugIssue.Category.LOGIC_ERROR,
                "/A.java", 1, "d", "f");
        BugIssue b = new BugIssue(BugIssue.Severity.HIGH, BugIssue.Category.LOGIC_ERROR,
                "/A.java", 1, "d", "f");
        assertNotEquals(a.getId(), b.getId());
    }

    // ── BugReport ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("BugReport — totalIssues reflects added issues")
    void reportTotalIssues() {
        assertEquals(0, report.getTotalIssues());
        report.addIssue(makeIssue(BugIssue.Severity.HIGH));
        report.addIssue(makeIssue(BugIssue.Severity.MEDIUM));
        assertEquals(2, report.getTotalIssues());
    }

    @Test
    @DisplayName("BugReport — countBySeverity groups correctly")
    void reportCountBySeverity() {
        report.addIssue(makeIssue(BugIssue.Severity.CRITICAL));
        report.addIssue(makeIssue(BugIssue.Severity.CRITICAL));
        report.addIssue(makeIssue(BugIssue.Severity.LOW));

        Map<BugIssue.Severity, Long> counts = report.countBySeverity();
        assertEquals(2L, counts.get(BugIssue.Severity.CRITICAL));
        assertEquals(1L, counts.get(BugIssue.Severity.LOW));
        assertNull(counts.get(BugIssue.Severity.HIGH), "No HIGH issues were added");
    }

    @Test
    @DisplayName("BugReport — countRepaired only counts repaired issues")
    void reportCountRepaired() {
        BugIssue a = makeIssue(BugIssue.Severity.HIGH);
        BugIssue b = makeIssue(BugIssue.Severity.LOW);
        b.setRepaired(true);
        report.addIssue(a);
        report.addIssue(b);

        assertEquals(1L, report.countRepaired());
    }

    @Test
    @DisplayName("BugReport — getIssues returns unmodifiable list")
    void reportIssuesListIsUnmodifiable() {
        report.addIssue(makeIssue(BugIssue.Severity.INFO));
        assertThrows(UnsupportedOperationException.class,
                () -> report.getIssues().add(makeIssue(BugIssue.Severity.HIGH)));
    }

    @Test
    @DisplayName("BugReport — metadata fields are stored")
    void reportMetadata() {
        report.setFilesScanned(10);
        report.setScanDurationMs(250L);
        assertEquals("test-project", report.getProjectName());
        assertEquals(10,   report.getFilesScanned());
        assertEquals(250L, report.getScanDurationMs());
        assertNotNull(report.getScannedAt());
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private BugIssue makeIssue(BugIssue.Severity severity) {
        return new BugIssue(severity, BugIssue.Category.OTHER, "/test.java", 1, "desc", "fix");
    }
}
