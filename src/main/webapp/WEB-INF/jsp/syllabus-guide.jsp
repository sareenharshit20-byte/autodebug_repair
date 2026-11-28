<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>AutoDebug — Advanced Java Syllabus Architecture</title>
    <style>
        :root {
            --bg-dark: #0d1117;
            --bg-panel: #131a24;
            --bg-card: #1b2533;
            --accent-blue: #38bdf8;
            --accent-purple: #a78bfa;
            --text-primary: #f1f5f9;
            --text-secondary: #94a3b8;
            --border-color: #1e2d3f;
        }
        body {
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
            background-color: var(--bg-dark);
            color: var(--text-primary);
            margin: 0; padding: 0; line-height: 1.6;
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
        .container { max-width: 1100px; margin: 30px auto; padding: 0 20px; }
        .card {
            background-color: var(--bg-card);
            border: 1px solid var(--border-color);
            border-radius: 8px;
            padding: 24px;
            margin-bottom: 24px;
        }
        h2 { color: var(--accent-blue); font-size: 18px; border-bottom: 1px solid var(--border-color); padding-bottom: 8px; }
        ul { padding-left: 20px; }
        li { margin-bottom: 8px; }
        code { background-color: var(--bg-dark); padding: 2px 6px; border-radius: 4px; font-family: Consolas, monospace; color: var(--accent-purple); font-size: 13px; }
    </style>
</head>
<body>

<div class="header">
    <div>
        <h1>AutoDebug Web Console</h1>
        <small style="color: var(--text-secondary)">Advanced Java Syllabus Architecture & Mapping Guide</small>
    </div>
    <div class="nav-links">
        <a href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
        <a href="${pageContext.request.contextPath}/history">History</a>
        <a href="${pageContext.request.contextPath}/syllabus" class="active">Syllabus Guide</a>
    </div>
</div>

<div class="container">
    <div class="card">
        <h2>SECTION A — OOP Concepts & Collection Framework</h2>
        <ul>
            <li><strong>Encapsulation, Inheritance, Abstraction, Polymorphism:</strong> <code>AbstractBugDetector</code> base class provides template method <code>detect()</code>, extended by 6 concrete detectors (<code>NullDereferenceDetector</code>, <code>ResourceLeakDetector</code>, <code>EmptyCatchDetector</code>, <code>MagicNumberDetector</code>, <code>StringComparisonDetector</code>, <code>ParseErrorDetector</code>).</li>
            <li><strong>Queue Interface:</strong> <code>ScanJobQueue</code> (using <code>ArrayDeque</code>) for FIFO scheduling of projects to scan.</li>
            <li><strong>Set Interface:</strong> <code>IssueSignatureSet</code> (using <code>LinkedHashSet</code>) for issue deduplication and diff calculation between scan runs.</li>
            <li><strong>Iterator Interface:</strong> <code>IssueFilterIterator</code> implements custom <code>Iterator&lt;BugIssue&gt;</code> with severity/category predicates.</li>
            <li><strong>ListIterator Interface:</strong> <code>ScanHistoryNavigator</code> provides bidirectional navigation across historical <code>BugReport</code>s.</li>
            <li><strong>Enumeration Interface:</strong> <code>AutoDebugConfiguration</code> manages system properties and traverses keys via legacy <code>Enumeration&lt;String&gt;</code>.</li>
        </ul>
    </div>

    <div class="card">
        <h2>SECTION B — GUI Development with Swing</h2>
        <ul>
            <li><strong>Frames & Panels:</strong> <code>MainDashboard</code> extends <code>JFrame</code>, uses <code>BorderLayout</code>, <code>GridLayout</code>, <code>BoxLayout</code>, and <code>FlowLayout</code>.</li>
            <li><strong>JTree & JList:</strong> Sidebar contains <code>JTree</code> for recursive Java project file exploration and <code>JList</code> for database scan history.</li>
            <li><strong>JTable:</strong> Sortable, customized column widths and <code>SeverityCellRenderer</code> color coding.</li>
            <li><strong>Controls & Events:</strong> <code>JTextField</code> with <code>DocumentListener</code> for real-time search, <code>JComboBox</code> for severity/category filters, <code>JRadioButton</code> and <code>ButtonGroup</code> for repair execution modes.</li>
            <li><strong>Concurrency:</strong> <code>SwingWorker</code> executes scanning, repair, verification, and database I/O asynchronously off the EDT.</li>
        </ul>
    </div>

    <div class="card">
        <h2>SECTION C — JDBC Database & Networking</h2>
        <ul>
            <li><strong>JDBC Persistence:</strong> <code>DatabaseManager</code> manages <code>Connection</code>, table creation via <code>Statement</code>, ACID transactions with <code>setAutoCommit(false)</code>, <code>commit()</code>, and <code>rollback()</code>.</li>
            <li><strong>DAOs:</strong> <code>ProjectDAO</code>, <code>ScanSessionDAO</code>, <code>BugIssueDAO</code>, <code>RepairDAO</code>, <code>VerificationDAO</code> using <code>PreparedStatement</code> and <code>ResultSet</code>.</li>
            <li><strong>Client-Server Networking:</strong> Multi-threaded <code>AutoDebugServer</code> uses <code>ServerSocket</code> with worker thread pool, executing remote <code>PING</code>, <code>STATUS</code>, <code>SCAN</code>, <code>GET_REPORT</code> commands; connected via <code>AutoDebugClient</code> socket.</li>
            <li><strong>Network Diagnostics:</strong> <code>NetworkUtils</code> (<code>InetAddress</code>) and <code>NetworkHealthChecker</code> (<code>URL</code> and <code>HttpURLConnection</code>).</li>
        </ul>
    </div>

    <div class="card">
        <h2>SECTION D — Servlets, JSP, Spring Boot & Hibernate</h2>
        <ul>
            <li><strong>Servlets:</strong> <code>DashboardServlet</code>, <code>ScanServlet</code>, <code>ScanResultsServlet</code>, <code>RepairServlet</code>, <code>ApiServlet</code> demonstrate servlet lifecycle, <code>ServletConfig</code>, <code>ServletContext</code>, session handling, and MVC forwarding.</li>
            <li><strong>JSP:</strong> <code>dashboard.jsp</code>, <code>scan-results.jsp</code>, <code>history.jsp</code>, <code>syllabus-guide.jsp</code> utilizing JSTL tags (<code>&lt;c:forEach&gt;</code>, <code>&lt;c:if&gt;</code>) and Expression Language.</li>
            <li><strong>Spring Boot:</strong> <code>AutoDebugWebApplication</code>, <code>AutoDebugApiController</code> (<code>@RestController</code>), <code>AutoDebugWebController</code> (<code>@Controller</code>).</li>
            <li><strong>Hibernate / JPA:</strong> <code>ProjectEntity</code>, <code>ScanSessionEntity</code>, <code>BugIssueEntity</code>, <code>RepairRecordEntity</code> with Spring Data JPA Repositories.</li>
        </ul>
    </div>
</div>

</body>
</html>

