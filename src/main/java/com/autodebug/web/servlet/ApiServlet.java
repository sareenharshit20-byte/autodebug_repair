package com.autodebug.web.servlet;

import com.autodebug.database.ScanSessionDAO;
import com.autodebug.model.BugReport;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Section D Part 1: Low-level Servlet demonstrating direct HTTP response streaming,
 * JSON content-type negotiation, and status codes.
 */
@WebServlet(name = "ApiServlet", urlPatterns = {"/api-servlet/report"})
public class ApiServlet extends HttpServlet {

    private final ScanSessionDAO sessionDAO = new ScanSessionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String sessionId = req.getParameter("sessionId");
        resp.setContentType("application/json; charset=UTF-8");

        PrintWriter out = resp.getWriter();
        if (sessionId == null || sessionId.trim().isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.write("{\"error\": \"Missing sessionId parameter\"}");
            return;
        }

        try {
            Optional<BugReport> reportOpt = sessionDAO.loadBugReport(sessionId);
            if (reportOpt.isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.write("{\"error\": \"Session not found\"}");
                return;
            }

            BugReport report = reportOpt.get();
            resp.setStatus(HttpServletResponse.SC_OK);
            out.write(String.format("""
                {
                  "sessionId": "%s",
                  "projectName": "%s",
                  "filesScanned": %d,
                  "totalIssues": %d,
                  "scanDurationMs": %d
                }
                """,
                    sessionId,
                    report.getProjectName(),
                    report.getFilesScanned(),
                    report.getTotalIssues(),
                    report.getScanDurationMs()
            ));

        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}

