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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class OriginalProjectReproductionTest {

    private static final Logger log = LoggerFactory.getLogger(OriginalProjectReproductionTest.class);

    @Test
    @DisplayName("Reproduction test on original repository")
    void testOriginalProjectWorkflow() throws Exception {
        Path projectRoot = Path.of(".").toAbsolutePath().normalize();
        log.info("=== STEP 1: SCANNING ORIGINAL PROJECT: {} ===", projectRoot);

        BasicProjectScanner scanner = new BasicProjectScanner();
        BugReport report = scanner.scan(projectRoot, (file, current, total) -> {
            if (current % 10 == 0 || current == total) {
                log.info("Scan progress: {}/{} ({})", current, total, file);
            }
        });

        log.info("Scan finished: {} files, {} issues, duration {} ms",
                report.getFilesScanned(), report.getTotalIssues(), report.getScanDurationMs());

        Map<BugIssue.Category, Long> byCat = report.getIssues().stream()
                .collect(Collectors.groupingBy(BugIssue::getCategory, Collectors.counting()));
        log.info("Issues by category: {}", byCat);

        Map<BugIssue.Severity, Long> bySev = report.getIssues().stream()
                .collect(Collectors.groupingBy(BugIssue::getSeverity, Collectors.counting()));
        log.info("Issues by severity: {}", bySev);

        List<BugIssue> stringIssues = report.getIssues().stream()
                .filter(i -> i.getCategory() == BugIssue.Category.LOGIC_ERROR)
                .toList();
        log.info("String comparison issues count: {}", stringIssues.size());
        for (BugIssue issue : stringIssues) {
            log.info("  String issue in {}:{} -> {}", issue.getFilePath(), issue.getLineNumber(), issue.getDescription());
        }

        List<BugIssue> catchIssues = report.getIssues().stream()
                .filter(i -> i.getCategory() == BugIssue.Category.UNHANDLED_EXCEPTION)
                .toList();
        log.info("Unhandled exception issues count: {}", catchIssues.size());
        for (BugIssue issue : catchIssues) {
            log.info("  Catch issue in {}:{} -> {}", issue.getFilePath(), issue.getLineNumber(), issue.getDescription());
        }

        log.info("=== STEP 2: ATTEMPTING REPAIR ===");
        DefaultRepairEngine repairEngine = new DefaultRepairEngine();
        RepairEngine.RepairResult repairResult = repairEngine.repair(report, (issue, success) -> {
            log.info("Repair attempt for {}:{} -> success={}", issue.getFilePath(), issue.getLineNumber(), success);
        });

        log.info("Repair result: attempted={}, succeeded={}, failed={}",
                repairResult.attempted(), repairResult.succeeded(), repairResult.failed());
        log.info("Isolated working copy root: {}", report.getRepairedRoot());
        log.info("Applied changes count: {}", report.getAppliedChanges().size());
        for (var change : report.getAppliedChanges()) {
            log.info("  Applied change: {} in {}:{}", change.description(), change.filePath(), change.lineNumber());
        }

        log.info("=== STEP 3: ATTEMPTING VERIFICATION ===");
        DefaultVerificationEngine verifier = new DefaultVerificationEngine();
        VerificationEngine.VerificationResult verResult = verifier.verify(report);

        log.info("Verification result: compilationPassed={}, testsPassed={}, isFullyVerified={}",
                verResult.compilationPassed(), verResult.testsPassed(), verResult.isFullyVerified());
        log.info("Verification details:\n{}", verResult.details());

        long verifiedCount = report.getIssues().stream().filter(BugIssue::isVerified).count();
        long repairedCount = report.getIssues().stream().filter(BugIssue::isRepaired).count();
        log.info("Final counts: repaired={}, verified={}", repairedCount, verifiedCount);
    }
}
