package com.autodebug.database;

import com.autodebug.model.BugIssue;
import com.autodebug.model.BugReport;
import com.autodebug.model.RepairChange;
import com.autodebug.verifier.VerificationEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests verifying the Section C Part 1 JDBC Database & Transaction Architecture:
 * Connection, Statement, PreparedStatement, ResultSet, SQLException, and commit/rollback.
 */
class JdbcDatabaseTest {

    private DatabaseManager dbManager;
    private ProjectDAO projectDAO;
    private ScanSessionDAO sessionDAO;
    private BugIssueDAO bugIssueDAO;
    private RepairDAO repairDAO;
    private VerificationDAO verificationDAO;

    @BeforeEach
    void setUp() {
        // Use an isolated in-memory H2 database per test
        String uniqueDbName = "testdb_" + UUID.randomUUID().toString().replace('-', '_');
        String testUrl = "jdbc:h2:mem:" + uniqueDbName + ";MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1";
        dbManager = new DatabaseManager(testUrl, "sa", "");
        projectDAO = new ProjectDAO(dbManager);
        sessionDAO = new ScanSessionDAO(dbManager);
        bugIssueDAO = new BugIssueDAO(dbManager);
        repairDAO = new RepairDAO(dbManager);
        verificationDAO = new VerificationDAO(dbManager);
    }

    @Test
    @DisplayName("Statement: initSchema successfully creates all tables")
    void testInitSchema() throws SQLException {
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement()) {
            assertDoesNotThrow(() -> stmt.executeQuery("SELECT count(*) FROM projects"));
            assertDoesNotThrow(() -> stmt.executeQuery("SELECT count(*) FROM scan_sessions"));
            assertDoesNotThrow(() -> stmt.executeQuery("SELECT count(*) FROM bug_issues"));
            assertDoesNotThrow(() -> stmt.executeQuery("SELECT count(*) FROM repair_records"));
            assertDoesNotThrow(() -> stmt.executeQuery("SELECT count(*) FROM verification_records"));
        }
    }

    @Test
    @DisplayName("PreparedStatement & ResultSet: ProjectDAO CRUD operations")
    void testProjectCRUD() throws SQLException {
        String id = "proj-1";
        ProjectDAO.ProjectRecord record = new ProjectDAO.ProjectRecord(
                id, "AutoDebugSample", "/path/to/project", Instant.now()
        );

        projectDAO.save(record);

        Optional<ProjectDAO.ProjectRecord> fetched = projectDAO.findById(id);
        assertTrue(fetched.isPresent());
        assertEquals("AutoDebugSample", fetched.get().name());
        assertEquals("/path/to/project", fetched.get().rootPath());

        List<ProjectDAO.ProjectRecord> all = projectDAO.findAll();
        assertEquals(1, all.size());

        assertTrue(projectDAO.delete(id));
        assertTrue(projectDAO.findById(id).isEmpty());
    }

    @Test
    @DisplayName("Transaction: Atomicity & Rollback upon failure")
    void testTransactionRollback() {
        assertThrows(SQLException.class, () -> {
            dbManager.executeInTransaction(conn -> {
                ProjectDAO.ProjectRecord valid = new ProjectDAO.ProjectRecord(
                        "tx-proj-1", "TxProject", "/path/tx", Instant.now()
                );
                projectDAO.saveInTransaction(conn, valid);

                // Deliberately trigger a SQLException (duplicate key or invalid SQL)
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("INSERT INTO non_existent_table VALUES ('err')");
                }
                return null;
            });
        });

        // Verify the project was rolled back and is NOT in the database
        assertDoesNotThrow(() -> {
            Optional<ProjectDAO.ProjectRecord> rolledBack = projectDAO.findById("tx-proj-1");
            assertTrue(rolledBack.isEmpty(), "Transaction rollback should have discarded tx-proj-1");
        });
    }

    @Test
    @DisplayName("ScanSessionDAO: Transactional save and reload of full BugReport")
    void testSaveAndLoadBugReport() throws SQLException {
        BugReport report = new BugReport("SampleApp", Path.of("/workspace/SampleApp"));
        report.setFilesScanned(12);
        report.setScanDurationMs(450);

        BugIssue issue1 = new BugIssue(
                BugIssue.Severity.HIGH,
                BugIssue.Category.NULL_POINTER,
                "src/Service.java",
                42,
                "Potential NPE on obj",
                "Add null check"
        );
        BugIssue issue2 = new BugIssue(
                BugIssue.Severity.MEDIUM,
                BugIssue.Category.RESOURCE_LEAK,
                "src/Repo.java",
                18,
                "Stream not closed",
                "Wrap in try-with-resources"
        );
        report.addIssue(issue1);
        report.addIssue(issue2);

        RepairChange change = new RepairChange(
                issue1.getId(),
                "src/Service.java",
                42,
                "Added null guard",
                "obj.action();",
                "if (obj != null) { obj.action(); }"
        );
        report.addAppliedChange(change);

        String sessionId = sessionDAO.saveBugReport(report);
        assertNotNull(sessionId);

        // Verify loaded report
        Optional<BugReport> loadedOpt = sessionDAO.loadBugReport(sessionId);
        assertTrue(loadedOpt.isPresent());
        BugReport loaded = loadedOpt.get();
        assertEquals("SampleApp", loaded.getProjectName());
        assertEquals(12, loaded.getFilesScanned());
        assertEquals(2, loaded.getTotalIssues());

        // Verify repair record
        List<RepairDAO.RepairRecord> repairs = repairDAO.findBySessionId(sessionId);
        assertEquals(1, repairs.size());
        assertEquals("src/Service.java", repairs.get(0).filePath());

        // Verify verification record
        VerificationEngine.VerificationResult verResult = new VerificationEngine.VerificationResult(
                true, true, 5, 0, "All tests passed"
        );
        verificationDAO.saveVerification(sessionId, verResult);

        Optional<VerificationDAO.StoredVerification> storedVer = verificationDAO.findBySessionId(sessionId);
        assertTrue(storedVer.isPresent());
        assertTrue(storedVer.get().compilationPassed());
        assertTrue(storedVer.get().testsPassed());
        assertEquals(5, storedVer.get().testTotal());
    }
}

