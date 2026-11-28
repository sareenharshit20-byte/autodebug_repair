package com.autodebug;

import com.autodebug.model.BugIssue;
import com.autodebug.model.BugReport;
import com.autodebug.repair.DefaultRepairEngine;
import com.autodebug.repair.RepairEngine;
import com.autodebug.scanner.BasicProjectScanner;
import com.autodebug.verifier.DefaultVerificationEngine;
import com.autodebug.verifier.VerificationEngine;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("End-to-End Demonstration Workflow Test")
public class DemoWorkflowTest {

    @Test
    @DisplayName("Complete end-to-end demonstration workflow on demo_project")
    void testDemonstrationWorkflow() throws Exception {
        Path demoRoot = Path.of("demo_project").toAbsolutePath().normalize();
        assertTrue(Files.isDirectory(demoRoot), "demo_project directory must exist at " + demoRoot);

        // 1. Snapshot original file contents to verify immutability
        Path authServiceOrig = demoRoot.resolve("src/main/java/com/demo/AuthService.java");
        Path dataParserOrig  = demoRoot.resolve("src/main/java/com/demo/DataParser.java");
        Path serverConfigOrig = demoRoot.resolve("src/main/java/com/demo/ServerConfig.java");

        String authOrigContent = Files.readString(authServiceOrig);
        String parserOrigContent = Files.readString(dataParserOrig);
        String configOrigContent = Files.readString(serverConfigOrig);

        assertTrue(authOrigContent.contains("role == \"ADMIN\""), "Original file must have intentional defect");
        assertTrue(parserOrigContent.contains("catch (NumberFormatException e) {"), "Original file must have empty catch");

        // 2. Scan the demo project
        BasicProjectScanner scanner = new BasicProjectScanner();
        BugReport report = scanner.scan(demoRoot, null);

        assertEquals(5, report.getFilesScanned(), "Must scan all 5 Java source files in demo_project");
        assertTrue(report.getTotalIssues() >= 3, "Must find issues in demo files");

        // Verify detected categories
        boolean hasLogicError = report.getIssues().stream().anyMatch(i -> i.getCategory() == BugIssue.Category.LOGIC_ERROR);
        boolean hasEmptyCatch = report.getIssues().stream().anyMatch(i -> i.getCategory() == BugIssue.Category.UNHANDLED_EXCEPTION);
        boolean hasStyle = report.getIssues().stream().anyMatch(i -> i.getCategory() == BugIssue.Category.STYLE);

        assertTrue(hasLogicError, "Should detect string comparison defect");
        assertTrue(hasEmptyCatch, "Should detect empty catch defect");
        assertTrue(hasStyle, "Should detect magic number style defect");

        // 3. Execute Automatic Repair on isolated working copy
        DefaultRepairEngine repairEngine = new DefaultRepairEngine();
        RepairEngine.RepairResult repairResult = repairEngine.repair(report, null);

        assertTrue(repairResult.succeeded() >= 2, "Should repair string comparison and empty catch");
        assertTrue(repairResult.failed() >= 1, "Should skip magic numbers / style issue");

        // 4. Critical check: original files MUST remain completely UNTOUCHED
        assertEquals(authOrigContent, Files.readString(authServiceOrig), "Original AuthService.java must not be changed");
        assertEquals(parserOrigContent, Files.readString(dataParserOrig), "Original DataParser.java must not be changed");
        assertEquals(configOrigContent, Files.readString(serverConfigOrig), "Original ServerConfig.java must not be changed");

        // 5. Verify that repairs were written to the isolated copy
        Path isolatedRoot = report.getRepairedRoot();
        assertNotNull(isolatedRoot);
        assertNotEquals(demoRoot, isolatedRoot);

        Path repairedAuth = isolatedRoot.resolve("src/main/java/com/demo/AuthService.java");
        Path repairedParser = isolatedRoot.resolve("src/main/java/com/demo/DataParser.java");

        String repairedAuthContent = Files.readString(repairedAuth);
        assertTrue(repairedAuthContent.contains("\"ADMIN\".equals(role)"),
                "Repaired copy must contain .equals() comparison");

        String repairedParserContent = Files.readString(repairedParser);
        assertTrue(repairedParserContent.contains("e.printStackTrace();"),
                "Repaired copy must contain printStackTrace()");

        // 6. Execute Verification Engine on the repaired project
        DefaultVerificationEngine verifier = new DefaultVerificationEngine();
        VerificationEngine.VerificationResult verResult = verifier.verify(report);

        assertTrue(verResult.compilationPassed(), "Repaired project must compile cleanly");
        assertTrue(verResult.testsPassed(), "Repaired project unit tests must pass (AuthServiceTest + DataParserTest)");
        assertTrue(verResult.isFullyVerified(), "Project must be fully verified");

        // 7. Check issue verification states
        List<BugIssue> repairedIssues = report.getIssues().stream().filter(BugIssue::isRepaired).toList();
        for (BugIssue issue : repairedIssues) {
            assertTrue(issue.isVerified(), "Successfully repaired issues must be marked as verified");
        }
    }
}
