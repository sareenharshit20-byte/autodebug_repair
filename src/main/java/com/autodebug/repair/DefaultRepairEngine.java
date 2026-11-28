package com.autodebug.repair;

import com.autodebug.model.BugIssue;
import com.autodebug.model.BugReport;
import com.autodebug.model.RepairChange;
import com.autodebug.repair.strategy.EmptyCatchRepairStrategy;
import com.autodebug.repair.strategy.RepairStrategy;
import com.autodebug.repair.strategy.StringComparisonRepairStrategy;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

/**
 * Concrete automated repair engine using the Strategy pattern.
 *
 * <p>Safety guarantee:
 * <ul>
 *   <li>The user's original source code is NEVER modified.</li>
 *   <li>All repairs are applied strictly inside an isolated working copy directory.</li>
 *   <li>Every modification is recorded as a {@link RepairChange}.</li>
 * </ul>
 *
 * <p>Dispatches to registered {@link RepairStrategy} implementations for supported categories.
 * All uncertain, unsupported, or speculative issues are skipped to preserve code correctness.
 */
public class DefaultRepairEngine implements RepairEngine {

    private static final Logger log = LoggerFactory.getLogger(DefaultRepairEngine.class);

    private final List<RepairStrategy> strategies;

    public DefaultRepairEngine() {
        this(List.of(
                new StringComparisonRepairStrategy(),
                new EmptyCatchRepairStrategy()
        ));
    }

    public DefaultRepairEngine(List<RepairStrategy> strategies) {
        this.strategies = new ArrayList<>(strategies);
    }

    @Override
    public RepairResult repair(BugReport report, RepairProgressListener listener) {
        if (report == null || report.getProjectRoot() == null) {
            log.warn("Repair called with null report or project root");
            return new RepairResult(0, 0, 0);
        }

        Path originalRoot = report.getProjectRoot().toAbsolutePath().normalize();
        Path isolatedRoot;
        try {
            isolatedRoot = createIsolatedWorkingCopy(originalRoot);
            report.setRepairedRoot(isolatedRoot);
            log.info("Created isolated working copy at: {}", isolatedRoot);
        } catch (IOException e) {
            log.error("Failed to create isolated working copy: {}", e.getMessage(), e);
            return new RepairResult(report.getTotalIssues(), 0, report.getTotalIssues());
        }

        int attempted = 0;
        int succeeded = 0;
        int failed    = 0;

        // Group issues by file path
        Map<String, List<BugIssue>> issuesByFile = new LinkedHashMap<>();
        for (BugIssue issue : report.getIssues()) {
            issuesByFile.computeIfAbsent(issue.getFilePath(), k -> new ArrayList<>()).add(issue);
        }

        for (Map.Entry<String, List<BugIssue>> entry : issuesByFile.entrySet()) {
            String origFilePathStr = entry.getKey();
            List<BugIssue> issues = entry.getValue();

            Path isolatedFile = resolveIsolatedPath(originalRoot, isolatedRoot, origFilePathStr);
            if (isolatedFile == null || !Files.isRegularFile(isolatedFile)) {
                log.warn("Target file does not exist in isolated copy: {}", isolatedFile);
                for (BugIssue issue : issues) {
                    attempted++;
                    failed++;
                    issue.setRepaired(false);
                    if (listener != null) listener.onRepairAttempt(issue, false);
                }
                continue;
            }

            CompilationUnit cu;
            try {
                cu = StaticJavaParser.parse(isolatedFile);
            } catch (Exception e) {
                log.warn("Could not parse file in isolated copy {}: {}", isolatedFile, e.getMessage());
                for (BugIssue issue : issues) {
                    attempted++;
                    failed++;
                    issue.setRepaired(false);
                    if (listener != null) listener.onRepairAttempt(issue, false);
                }
                continue;
            }

            boolean fileModified = false;

            for (BugIssue issue : issues) {
                attempted++;
                boolean repairedThis = false;

                RepairStrategy matchedStrategy = strategies.stream()
                        .filter(s -> s.canRepair(issue))
                        .findFirst()
                        .orElse(null);

                if (matchedStrategy != null) {
                    try {
                        Optional<RepairChange> changeOpt = matchedStrategy.applyRepair(cu, issue, isolatedFile);
                        if (changeOpt.isPresent()) {
                            report.addAppliedChange(changeOpt.get());
                            repairedThis = true;
                        } else {
                            log.warn("Strategy {} could not find matching code to repair for issue {}",
                                    matchedStrategy.getName(), issue.getId());
                        }
                    } catch (Exception ex) {
                        log.warn("Strategy {} threw exception on issue {}: {}",
                                matchedStrategy.getName(), issue.getId(), ex.getMessage(), ex);
                    }
                } else {
                    log.info("Issue {} (Category: {}, Description: '{}') has no automated repair strategy — skipping safely",
                            issue.getId(), issue.getCategory(), issue.getDescription());
                }

                if (repairedThis) {
                    succeeded++;
                    fileModified = true;
                    issue.setRepaired(true);
                    if (listener != null) listener.onRepairAttempt(issue, true);
                } else {
                    failed++;
                    issue.setRepaired(false);
                    if (listener != null) listener.onRepairAttempt(issue, false);
                }
            }

            if (fileModified) {
                try {
                    Files.writeString(isolatedFile, cu.toString(), StandardCharsets.UTF_8);
                    log.info("Wrote repaired file to: {}", isolatedFile);
                } catch (IOException e) {
                    log.error("Failed to write repaired file {}: {}", isolatedFile, e.getMessage(), e);
                }
            }
        }

        RepairResult result = new RepairResult(attempted, succeeded, failed);
        log.info("Repair complete. {}", result.summary());
        return result;
    }

    /** Returns the list of registered repair strategies. */
    public List<RepairStrategy> getStrategies() {
        return Collections.unmodifiableList(strategies);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Resolves the corresponding file path in the isolated working directory.
     */
    private Path resolveIsolatedPath(Path originalRoot, Path isolatedRoot, String filePathStr) {
        try {
            Path origPath = Path.of(filePathStr).toAbsolutePath().normalize();
            if (origPath.startsWith(originalRoot)) {
                Path rel = originalRoot.relativize(origPath);
                return isolatedRoot.resolve(rel);
            }
            // If already relative
            return isolatedRoot.resolve(filePathStr);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Copies the original project directory tree to a new temporary isolated folder,
     * skipping target directories, .git, and common build outputs.
     */
    private Path createIsolatedWorkingCopy(Path sourceRoot) throws IOException {
        Path tempDir = Files.createTempDirectory("autodebug-repaired-");

        Files.walkFileTree(sourceRoot, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                String name = dir.getFileName() != null ? dir.getFileName().toString() : "";
                if (name.equals("target") || name.equals(".git") || name.equals(".svn")
                        || name.equals(".idea") || name.equals(".vscode")
                        || name.equals("build") || name.equals("out") || name.equals("node_modules")) {
                    return FileVisitResult.SKIP_SUBTREE;
                }
                Path rel = sourceRoot.relativize(dir);
                Path targetDir = tempDir.resolve(rel);
                if (!Files.exists(targetDir)) {
                    Files.createDirectories(targetDir);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Path rel = sourceRoot.relativize(file);
                Path targetFile = tempDir.resolve(rel);
                Files.copy(file, targetFile, StandardCopyOption.REPLACE_EXISTING);
                return FileVisitResult.CONTINUE;
            }
        });

        return tempDir;
    }
}
