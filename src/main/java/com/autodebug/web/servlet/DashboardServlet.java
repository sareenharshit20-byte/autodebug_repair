package com.autodebug.web.servlet;

import com.autodebug.database.ScanSessionDAO;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Section D Part 1: Demonstrates Servlet Lifecycle, {@link ServletConfig}, {@link jakarta.servlet.ServletContext},
 * and MVC forwarding to JSP views.
 */
@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard", ""})
public class DashboardServlet extends HttpServlet {

    private ScanSessionDAO sessionDAO;
    private String engineVersion;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.sessionDAO = new ScanSessionDAO();
        this.engineVersion = config.getServletContext().getInitParameter("engineVersion");
        if (this.engineVersion == null) {
            this.engineVersion = "1.0.0-SNAPSHOT";
        }
        config.getServletContext().log("DashboardServlet initialized with engine version: " + engineVersion);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Set HTTP response headers
        resp.setContentType("text/html; charset=UTF-8");
        resp.setHeader("X-AutoDebug-Engine", engineVersion);

        try {
            List<ScanSessionDAO.SessionSummary> recentScans = sessionDAO.getRecentSessions(20);
            req.setAttribute("recentScans", recentScans);
            req.setAttribute("engineVersion", engineVersion);
            req.setAttribute("activeTab", "dashboard");
        } catch (SQLException e) {
            req.setAttribute("errorMessage", "Database query error: " + e.getMessage());
        }

        // MVC: Forward request and model to JSP View
        req.getRequestDispatcher("/WEB-INF/jsp/dashboard.jsp").forward(req, resp);
    }

    @Override
    public void destroy() {
        getServletContext().log("DashboardServlet destroyed gracefully");
        super.destroy();
    }
}

