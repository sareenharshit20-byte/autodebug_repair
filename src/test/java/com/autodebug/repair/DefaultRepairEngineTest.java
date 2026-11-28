package com.autodebug.repair;

import com.autodebug.model.BugIssue;
import com.autodebug.model.BugReport;
import com.autodebug.scanner.BasicProjectScanner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DefaultRepairEngine tests")
class DefaultRepairEngineTest {

    private final DefaultRepairEngine repairEngine = new DefaultRepairEngine();
    private final BasicProjectScanner scanner = new BasicProjectScanner();

    @Test
    @DisplayName("Repairs string comparison on isolated copy while leaving original file untouched")
    void repairsStringComparisonSafely(@TempDir Path projectDir) throws Exception {
        String originalContent = """
                package demo;
                public class Demo {
                    public boolean check(String val) {
                        return val == "approved";
                    }
                }
                """;
        Path javaFile = projectDir.resolve("demo/Demo.java");
        Files.createDirectories(javaFile.getParent());
        Files.writeString(javaFile, originalContent);

        BugReport report = scanner.scan(projectDir, null);
        assertEquals(1, report.getTotalIssues());
        BugIssue issue = report.getIssues().get(0);
        assertEquals(BugIssue.Category.LOGIC_ERROR, issue.getCategory());

        RepairEngine.RepairResult result = repairEngine.repair(report, null);

        assertEquals(1, result.attempted());
        assertEquals(1, result.succeeded());
        assertEquals(0, result.failed());
        assertTrue(issue.isRepaired());

        // 1. Verify original file is completely UNTOUCHED
        String currentOriginal = Files.readString(javaFile);
        assertEquals(originalContent, currentOriginal, "Original source file must be protected and untouched");

        // 2. Verify isolated copy contains the fix
        Path isolatedRoot = report.getRepairedRoot();
        assertNotNull(isolatedRoot, "Isolated working directory must be created");
        assertNotEquals(projectDir, isolatedRoot);

        Path repairedFile = isolatedRoot.resolve("demo/Demo.java");
        assertTrue(Files.exists(repairedFile));
        String repairedContent = Files.readString(repairedFile);
        assertTrue(repairedContent.contains("\"approved\".equals(val)"),
                "Repaired file should contain null-safe .equals() comparison. Content was:\n" + repairedContent);

        // 3. Verify applied changes recorded
        assertEquals(1, report.getAppliedChanges().size());
        assertEquals(issue.getId(), report.getAppliedChanges().get(0).issueId());
    }

    @Test
    @DisplayName("Repairs empty catch block with printStackTrace() on isolated copy")
    void repairsEmptyCatchSafely(@TempDir Path projectDir) throws Exception {
        String originalContent = """
                package demo;
                public class CatchDemo {
                    public void process() {
                        try {
                            int x = Integer.parseInt("invalid");
                        } catch (NumberFormatException ex) {
                        }
                    }
                }
                """;
        Path javaFile = projectDir.resolve("demo/CatchDemo.java");
        Files.createDirectories(javaFile.getParent());
        Files.writeString(javaFile, originalContent);

        BugReport report = scanner.scan(projectDir, null);
        assertTrue(report.getIssues().stream().anyMatch(i -> i.getCategory() == BugIssue.Category.UNHANDLED_EXCEPTION));

        RepairEngine.RepairResult result = repairEngine.repair(report, null);

        assertTrue(result.succeeded() >= 1);

        // Original file must remain untouched
        assertEquals(originalContent, Files.readString(javaFile));

        // Isolated copy must have ex.printStackTrace()
        Path repairedFile = report.getRepairedRoot().resolve("demo/CatchDemo.java");
        assertTrue(Files.exists(repairedFile));
        String repairedContent = Files.readString(repairedFile);
        assertTrue(repairedContent.contains("ex.printStackTrace();"),
                "Catch block should contain stack trace printing. Content was:\n" + repairedContent);
    }

    @Test
    @DisplayName("Skips uncertain or speculative issues without modifying code")
    void skipsUncertainIssues(@TempDir Path projectDir) throws Exception {
        String originalContent = """
                package demo;
                public class MagicDemo {
                    public int getTimeout() {
                        return 86400; // style issue
                    }
                }
                """;
        Path javaFile = projectDir.resolve("demo/MagicDemo.java");
        Files.createDirectories(javaFile.getParent());
        Files.writeString(javaFile, originalContent);

        BugReport report = scanner.scan(projectDir, null);
        assertEquals(1, report.getTotalIssues());
        assertEquals(BugIssue.Category.STYLE, report.getIssues().get(0).getCategory());

        RepairEngine.RepairResult result = repairEngine.repair(report, null);

        assertEquals(1, result.attempted());
        assertEquals(0, result.succeeded());
        assertEquals(1, result.failed());
        assertFalse(report.getIssues().get(0).isRepaired(), "Uncertain issues must not be marked repaired");
        assertEquals(0, report.getAppliedChanges().size());
    }
}

