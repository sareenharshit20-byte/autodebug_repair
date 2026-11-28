package com.autodebug.ui;

import com.autodebug.model.BugIssue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests verifying the Section B Swing UI model and components.
 */
class MainDashboardTest {

    @Test
    @DisplayName("IssueTableModel: correctly sets issues, columns, and value mappings")
    void testIssueTableModel() {
        MainDashboard.IssueTableModel model = new MainDashboard.IssueTableModel();
        assertEquals(0, model.getRowCount());
        assertEquals(7, model.getColumnCount());
        assertEquals("Severity", model.getColumnName(0));
        assertEquals("Line", model.getColumnName(4));

        BugIssue issue = new BugIssue(
                BugIssue.Severity.CRITICAL,
                BugIssue.Category.COMPILATION_ERROR,
                "src/Main.java",
                42,
                "Syntax error",
                "Fix semicolon"
        );
        issue.setRepaired(true);
        issue.setVerified(true);

        model.setIssues(List.of(issue));
        assertEquals(1, model.getRowCount());
        assertEquals(issue, model.getIssueAt(0));

        assertEquals("CRITICAL", model.getValueAt(0, 0));
        assertEquals("COMPILATION ERROR", model.getValueAt(0, 1));
        assertEquals("Syntax error", model.getValueAt(0, 2));
        assertEquals("Main.java", model.getValueAt(0, 3));
        assertEquals(42, model.getValueAt(0, 4));
        assertEquals("✅ Yes", model.getValueAt(0, 5));
        assertEquals("✅ Passed", model.getValueAt(0, 6));

        model.clearIssues();
        assertEquals(0, model.getRowCount());
    }
}

