package com.autodebug.web.servlet;

import com.autodebug.database.ScanSessionDAO;
import com.autodebug.model.BugReport;
import com.autodebug.scanner.BasicProjectScanner;
import com.autodebug.scanner.ProjectScanner.ScanException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

/**
 * Section D Part 1: Demonstrates HTTP POST handling, {@link HttpSession} management,
 * and redirect-after-post pattern.
 */
@WebServlet(name = "ScanServlet", urlPatterns = {"/scan"})
public class ScanServlet extends HttpServlet {

    private final ScanSessionDAO sessionDAO = new ScanSessionDAO();
    private final BasicProjectScanner scanner = new BasicProjectScanner();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String projectPathStr = req.getParameter("projectPath");
        if (projectPathStr == null || projectPathStr.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/dashboard?error=MissingProjectPath");
            return;
        }

        Path projectPath = Path.of(projectPathStr.trim());
        if (!Files.exists(projectPath) || !Files.isDirectory(projectPath)) {
            resp.sendRedirect(req.getContextPath() + "/dashboard?error=DirectoryNotFound");
            return;
        }

        try {
            // Run autonomous scan
            BugReport report = scanner.scan(projectPath, (currentFile, done, total) -> {});

            // Persist report via JDBC
            String sessionId = sessionDAO.saveBugReport(report);

            // Store in HTTP Session for fast retrieval
            HttpSession session = req.getSession(true);
            session.setAttribute("currentReport", report);
            session.setAttribute("currentSessionId", sessionId);
            session.setAttribute("flashMessage", "Scan completed: " + report.getTotalIssues() + " issues found!");

            // Redirect to results view
            resp.sendRedirect(req.getContextPath() + "/results?sessionId=" + sessionId);

        } catch (ScanException | SQLException e) {
            req.setAttribute("errorMessage", "Scan failed: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/jsp/dashboard.jsp").forward(req, resp);
        }
    }
}

