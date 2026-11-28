package com.autodebug.web.spring;

import com.autodebug.database.DatabaseManager;
import com.autodebug.database.ScanSessionDAO;
import com.autodebug.database.VerificationDAO;
import com.autodebug.entity.BugIssueEntity;
import com.autodebug.entity.ProjectEntity;
import com.autodebug.entity.ScanSessionEntity;
import com.autodebug.model.BugReport;
import com.autodebug.repair.DefaultRepairEngine;
import com.autodebug.repair.RepairEngine;
import com.autodebug.repository.BugIssueRepository;
import com.autodebug.repository.ProjectRepository;
import com.autodebug.repository.ScanSessionRepository;
import com.autodebug.scanner.BasicProjectScanner;
import com.autodebug.verifier.DefaultVerificationEngine;
import com.autodebug.verifier.VerificationEngine;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api")
public class AutoDebugApiController {

    private final ProjectRepository projectRepo;
    private final ScanSessionRepository sessionRepo;
    private final BugIssueRepository issueRepo;
    private final ScanSessionDAO sessionDAO = new ScanSessionDAO();
    private final VerificationDAO verificationDAO = new VerificationDAO();
    private final BasicProjectScanner scanner = new BasicProjectScanner();
    private final RepairEngine repairEngine = new DefaultRepairEngine();
    private final VerificationEngine verifier = new DefaultVerificationEngine();

    public AutoDebugApiController(ProjectRepository projectRepo,
                                  ScanSessionRepository sessionRepo,
                                  BugIssueRepository issueRepo) {
        this.projectRepo = projectRepo;
        this.sessionRepo = sessionRepo;
        this.issueRepo = issueRepo;
    }

    @GetMapping(value = {"/health", "/status"})
    public Map<String, Object> health() {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("status", "UP");
        res.put("service", "AutoDebug Engine");
        res.put("version", "1.0.0");
        res.put("timestamp", Instant.now().toString());
        res.put("databaseConnected", DatabaseManager.getInstance().checkStatus().connected());
        return res;
    }

    @GetMapping("/projects")
    public List<ProjectEntity> getProjects() {
        return projectRepo.findAll();
    }

    @PostMapping("/projects")
    public ResponseEntity<ProjectEntity> registerProject(@RequestBody Map<String, String> payload) {
        String name = payload.get("name");
        String path = payload.get("path");
        if (name == null || path == null || name.isBlank() || path.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        String id = UUID.nameUUIDFromBytes(path.getBytes()).toString();
        ProjectEntity p = new ProjectEntity(id, name, path, Instant.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(projectRepo.save(p));
    }

    @GetMapping(value = {"/scans", "/sessions"})
    public List<ScanSessionEntity> getSessions() {
        return sessionRepo.findRecentSessions();
    }

    @GetMapping("/scans/{id}")
    public ResponseEntity<Map<String, Object>> getScanById(@PathVariable String id) {
        try {
            Optional<BugReport> reportOpt = sessionDAO.loadBugReport(id);
            if (reportOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            BugReport report = reportOpt.get();
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("sessionId", id);
            data.put("projectName", report.getProjectName());
            data.put("filesScanned", report.getFilesScanned());
            data.put("totalIssues", report.getTotalIssues());
            data.put("scanDurationMs", report.getScanDurationMs());
            data.put("issues", report.getIssues());
            return ResponseEntity.ok(data);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/issues/{sessionId}")
    public List<BugIssueEntity> getIssuesBySession(@PathVariable String sessionId) {
        return issueRepo.findBySessionIdOrderByLineNumberAsc(sessionId);
    }

    @PostMapping("/scan")
    public ResponseEntity<Map<String, Object>> triggerScan(@RequestBody Map<String, String> payload) {
        String pathStr = payload.get("projectPath");
        if (pathStr == null || pathStr.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "projectPath is required"));
        }

        Path target = Path.of(pathStr);
        if (!Files.exists(target) || !Files.isDirectory(target)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Directory not found: " + pathStr));
        }

        try {
            BugReport report = scanner.scan(target, (file, done, total) -> {});

            String projectId = UUID.nameUUIDFromBytes(target.toString().getBytes()).toString();
            ProjectEntity project = projectRepo.findById(projectId)
                    .orElseGet(() -> projectRepo.save(new ProjectEntity(
                            projectId,
                            report.getProjectName(),
                            target.toString(),
                            Instant.now()
                    )));

            String sessionId = UUID.randomUUID().toString();
            ScanSessionEntity session = new ScanSessionEntity(
                    sessionId,
                    project,
                    report.getScannedAt(),
                    report.getFilesScanned(),
                    report.getScanDurationMs(),
                    report.getTotalIssues(),
                    null
            );
            sessionRepo.save(session);
            sessionDAO.saveBugReport(report);

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("sessionId", sessionId);
            resp.put("projectName", report.getProjectName());
            resp.put("filesScanned", report.getFilesScanned());
            resp.put("totalIssues", report.getTotalIssues());
            resp.put("scanDurationMs", report.getScanDurationMs());
            return ResponseEntity.status(HttpStatus.CREATED).body(resp);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/repair/{sessionId}")
    public ResponseEntity<Map<String, Object>> repairSession(@PathVariable String sessionId) {
        try {
            Optional<BugReport> reportOpt = sessionDAO.loadBugReport(sessionId);
            if (reportOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            BugReport report = reportOpt.get();
            RepairEngine.RepairResult res = repairEngine.repair(report, null);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("status", "SUCCESS");
            m.put("sessionId", sessionId);
            m.put("attempted", res.attempted());
            m.put("succeeded", res.succeeded());
            m.put("failed", res.failed());
            return ResponseEntity.ok(m);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/verify/{sessionId}")
    public ResponseEntity<Map<String, Object>> verifySession(@PathVariable String sessionId) {
        try {
            Optional<BugReport> reportOpt = sessionDAO.loadBugReport(sessionId);
            if (reportOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            BugReport report = reportOpt.get();
            VerificationEngine.VerificationResult ver = verifier.verify(report);
            verificationDAO.saveVerification(sessionId, ver);

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("status", "SUCCESS");
            m.put("sessionId", sessionId);
            m.put("verified", ver.isFullyVerified());
            m.put("compilationPassed", ver.compilationPassed());
            m.put("testsPassed", ver.testsPassed());
            m.put("testTotal", ver.testTotal());
            m.put("testFailed", ver.testFailed());
            m.put("details", ver.details());
            return ResponseEntity.ok(m);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
