<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>AutoDebug — Database History</title>
    <style>
        :root {
            --bg-dark: #0d1117;
            --bg-panel: #131a24;
            --bg-card: #1b2533;
            --accent-blue: #38bdf8;
            --text-primary: #f1f5f9;
            --text-secondary: #94a3b8;
            --border-color: #1e2d3f;
            --btn-green: #22c55e;
        }
        body {
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
            background-color: var(--bg-dark);
            color: var(--text-primary);
            margin: 0; padding: 0;
        }
        .header {
            background-color: var(--bg-panel);
            border-bottom: 1px solid var(--border-color);
            padding: 16px 32px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .header h1 { margin: 0; font-size: 20px; color: var(--accent-blue); }
        .nav-links a { color: var(--text-secondary); text-decoration: none; margin-left: 20px; font-size: 14px; }
        .nav-links a:hover, .nav-links a.active { color: var(--accent-blue); }
        .container { max-width: 1200px; margin: 30px auto; padding: 0 20px; }
        .card {
            background-color: var(--bg-card);
            border: 1px solid var(--border-color);
            border-radius: 8px;
            padding: 24px;
        }
        table { width: 100%; border-collapse: collapse; margin-top: 14px; }
        th, td { text-align: left; padding: 12px; border-bottom: 1px solid var(--border-color); font-size: 13px; }
        th { color: var(--text-secondary); text-transform: uppercase; font-size: 11px; }
        tr:hover { background-color: #263d56; }
        .btn {
            background-color: var(--btn-green);
            color: #fff;
            border: none;
            border-radius: 6px;
            padding: 6px 12px;
            font-size: 12px;
            font-weight: bold;
            cursor: pointer;
            text-decoration: none;
        }
    </style>
</head>
<body>

<div class="header">
    <div>
        <h1>AutoDebug Web Console</h1>
        <small style="color: var(--text-secondary)">Persistent Scan History (H2 Database / JDBC & JPA Repository)</small>
    </div>
    <div class="nav-links">
        <a href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
        <a href="${pageContext.request.contextPath}/history" class="active">History</a>
        <a href="${pageContext.request.contextPath}/syllabus">Syllabus Guide</a>
    </div>
</div>

<div class="container">
    <div class="card">
        <h2 style="margin-top: 0; color: var(--accent-blue);">All Recorded Scan Sessions</h2>
        <table>
            <thead>
                <tr>
                    <th>Session ID</th>
                    <th>Project Name</th>
                    <th>Scanned At</th>
                    <th>Files Scanned</th>
                    <th>Total Issues</th>
                    <th>Duration</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${not empty sessions}">
                        <c:forEach var="s" items="${sessions}">
                            <tr>
                                <td style="font-family: monospace; font-size: 11px;">${s.id()}</td>
                                <td><strong>${s.projectName()}</strong></td>
                                <td>${s.scannedAt()}</td>
                                <td>${s.filesScanned()}</td>
                                <td><strong>${s.totalIssues()}</strong></td>
                                <td>${s.scanDurationMs()} ms</td>
                                <td>
                                    <a class="btn" href="${pageContext.request.contextPath}/results?sessionId=${s.id()}">View</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="7" style="text-align: center; color: var(--text-secondary); padding: 30px;">
                                No scan history found.
                            </td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

</body>
</html>

