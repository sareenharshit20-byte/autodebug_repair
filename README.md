# AutoDebug — Autonomous Java Debugging and Repair Engine

**AutoDebug** is an autonomous Java software debugging, repair, and verification system built with Java 17 and Maven. It combines recursive AST-based static code analysis (JavaParser), dynamic Maven compilation-error detection, automated code repair strategies, isolated verification testing, dual-database JDBC persistence, multi-threaded TCP socket networking, and pure Java `HttpServlet` REST endpoints.

---

## 🌟 Core Syllabus Integration

AutoDebug integrates the three primary Advanced Java evaluation topics into a single cohesive production-grade application:

| Topic | Key Classes / Interfaces | Features Implemented |
|---|---|---|
| **1. JDBC Database Integration** | `java.sql.Connection`, `DriverManager`, `PreparedStatement`, `Statement`, `ResultSet`, `SQLException`, `DatabaseManager`, `ProjectDAO`, `ScanSessionDAO`, `BugIssueDAO`, `RepairRecordDAO` | • Dual MySQL & H2 embedded compatibility<br>• Schema initialization from DDL (`schema.sql`)<br>• CRUD persistence for projects, sessions, issues, repairs, verification<br>• ACID Transaction management (`setAutoCommit(false)`, `commit()`, `rollback()`)<br>• External configuration (`config/database.properties` or environment variables)<br>• Live DB Status Inspector in GUI |
| **2. Socket Programming** | `java.net.ServerSocket`, `Socket`, `InetAddress`, `AutoDebugServer`, `AutoDebugClient` | • Multi-threaded TCP daemon on port `9876`<br>• Client connection lifecycle and thread pool (`CachedThreadPool`)<br>• Line-oriented custom ASCII protocol (`PING`, `STATUS`, `SCAN`, `GET_SCAN_HISTORY`, `GET_ISSUES`, `GET_REPORT`, `REPAIR`, `VERIFY`, `EXPORT_REPORT`, `HELP`, `QUIT`)<br>• Live interactive terminal & one-click action buttons in Swing GUI |
| **3. Servlet Programming** | `jakarta.servlet.http.HttpServlet`, `HttpServletRequest`, `HttpServletResponse`, `ServletConfig`, `ServletContext`, `HttpSession`, `AutoDebugRestServlet` | • Pure Java Servlet lifecycle (`init`, `service`, `doGet`, `doPost`, `destroy`)<br>• REST JSON streaming without framework magic<br>• Standard HTTP status codes (`200 OK`, `201 Created`, `400 Bad Request`, `404 Not Found`, `500 Server Error`)<br>• Web endpoints at `/servlet/api/*` and `/api/v1/*` |

---

## 🏗️ System Architecture

```
                                  ┌────────────────────────┐
                                  │   Java Swing GUI       │
                                  │   (MainDashboard)      │
                                  └───────────┬────────────┘
                                              │
                      ┌───────────────────────┼────────────────────────┐
                      ▼                       ▼                        ▼
           ┌─────────────────────┐ ┌────────────────────┐   ┌────────────────────┐
           │ Core Engine         │ │ TCP Socket Client  │   │ JDBC Inspector     │
           │ • ProjectScanner    │ │ • AutoDebugClient  │   │ • DatabaseManager  │
           │ • BugDetector       │ └─────────┬──────────┘   └─────────┬──────────┘
           │ • RepairEngine      │           │                        │
           │ • VerificationEngine│           │ TCP Port 9876          │ SQL Queries
           └──────────┬──────────┘           ▼                        ▼
                      │             ┌──────────────────┐    ┌────────────────────┐
                      │             │ AutoDebugServer  │    │ Relational DB      │
                      │             │ (Multi-Threaded) │    │ (MySQL or H2)      │
                      │             └────────┬─────────┘    └────────────────────┘
                      ▼                      │                        ▲
           ┌─────────────────────┐           │                        │
           │ Web & Servlets      │           │                        │
           │ • AutoDebugRest     │◄──────────┘                        │
           │   Servlet           │                                    │
           │ • Spring Boot MVC   ├────────────────────────────────────┘
           └─────────────────────┘
```

---

## 🚀 Quick Start & Build Instructions

### 1. Requirements
- **Java**: OpenJDK / Oracle JDK 17 or higher
- **Maven**: Apache Maven 3.8+
- **OS**: Windows, macOS, or Linux

### 2. Verify and Run All Tests
AutoDebug contains an automated JUnit 5 test suite covering all modules:
```bash
mvn test
```
*Current test suite status: 67 tests executed, 0 failures, 0 errors.*

### 3. Build Runnable Fat JAR
```bash
mvn clean package -DskipTests
```
This produces the self-contained executable JAR at `target/autodebug-repair-engine-1.0.0-SNAPSHOT.jar`.

---

## 🖥️ Running the Application

### Mode A: Java Swing Desktop Dashboard (Recommended for Evaluation)
Launches the full interactive UI featuring the bug scanner, repair console, JDBC inspector, and embedded TCP socket terminal:
```bash
java -jar target/autodebug-repair-engine-1.0.0-SNAPSHOT.jar --gui
# or via Maven
mvn exec:java -Dexec.args="--gui"
```

### Mode B: Standalone TCP Socket Server
Runs the high-concurrency multi-threaded TCP socket daemon on port 9876:
```bash
java -jar target/autodebug-repair-engine-1.0.0-SNAPSHOT.jar --server
# or specify a custom port
java -jar target/autodebug-repair-engine-1.0.0-SNAPSHOT.jar --server 9876
```

### Mode C: Web Interface & Servlets
Starts the embedded servlet container and web dashboard on `http://localhost:8080`:
```bash
java -jar target/autodebug-repair-engine-1.0.0-SNAPSHOT.jar --web
```
- Web Dashboard: `http://localhost:8080/dashboard`
- Pure Java Servlet API: `http://localhost:8080/servlet/api/status`

---

## 📋 Comprehensive Demonstration Guide for Evaluation

### DEMO 1: JDBC Database Integration & Transaction Management
AutoDebug persists all scan data, bug findings, repair actions, and verification results using standard JDBC.

1. **Dual Compatibility**:
   - By default, AutoDebug runs embedded in-memory H2 with `MODE=MySQL;DATABASE_TO_UPPER=false`, requiring zero external setup.
   - To connect to a live MySQL server, update `config/database.properties`:
     ```properties
     db.url=jdbc:mysql://localhost:3306/autodebug_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
     db.username=root
     db.password=your_password
     db.driver=com.mysql.cj.jdbc.Driver
     ```
2. **Schema & Tables** (`schema.sql`):
   - `projects`: Registered software projects.
   - `scan_sessions`: Audit timestamp, files scanned, issue count, scan duration.
   - `bug_issues`: Specific bugs detected (file, line number, category, severity, description, code snippet).
   - `repair_records`: Automated repair diffs, patch details, timestamp.
   - `verification_records`: Maven build exit codes, test pass/fail status, compilation logs.
3. **ACID Transaction Demonstration**:
   - `DatabaseManager.executeInTransaction(TransactionWork<T> work)` disables auto-commit (`conn.setAutoCommit(false)`), executes SQL operations, calls `conn.commit()`, and safely invokes `conn.rollback()` if an exception occurs.
   - Verified in `JdbcDatabaseTest.testTransactionRollback()`.
4. **GUI Inspector**:
   - In the Swing Dashboard, click **File -> JDBC Database Status & Inspector...**.
   - Displays real-time connection state, database product name/version, and active record counts in all 5 tables.

---

### DEMO 2: Socket Programming (TCP Server & Client)
AutoDebug implements a multi-threaded TCP network server enabling remote CI/CD tools or distributed CLI clients to trigger scans, fetch reports, and repair code over the network.

1. **Protocol Specification**:
   | Command | Format | Description |
   |---|---|---|
   | `PING` | `PING` | Health check. Server replies `PONG`. |
   | `STATUS` | `STATUS` | Returns server uptime, active threads, and connection count. |
   | `SCAN` | `SCAN <projectPath>` | Triggers a scan on the given path and returns session ID and issue counts. |
   | `GET_SCAN_HISTORY` | `GET_SCAN_HISTORY` | Returns all recorded scan sessions. |
   | `GET_ISSUES` | `GET_ISSUES <sessionId>` | Returns all detected bugs for a specific session. |
   | `GET_REPORT` | `GET_REPORT <sessionId>` | Returns formatted summary report for a scan session. |
   | `REPAIR` | `REPAIR <sessionId>` | Triggers automated repair on all repairable bugs. |
   | `VERIFY` | `VERIFY <sessionId>` | Compiles and executes tests on repaired code copy. |
   | `EXPORT_REPORT` | `EXPORT_REPORT <sessionId> <outputPath>` | Exports a full JSON report to disk. |
   | `HELP` | `HELP` | Lists available commands. |
   | `QUIT` | `QUIT` | Gracefully closes the client TCP connection. |

2. **Live Demonstration via Swing GUI**:
   - Open the **"🔌 Sockets"** tab in the left sidebar.
   - Click **Start Server (9876)** -> Server log shows: `[TCP Server started on port 9876]`.
   - Click **Connect** -> Client connects to `127.0.0.1:9876`.
   - Click **PING** -> Server responds: `PONG`.
   - Click **STATUS** -> Server responds: `OK: AutoDebug Server RUNNING | Active Threads: ...`.
   - Click **SCAN Project** -> Scans `demo_project` over TCP and returns detected bugs.
   - Click **REPAIR** and **VERIFY** -> Triggers repair engine and verification over TCP socket.

3. **Live Demonstration via Telnet / Netcat**:
   ```bash
   nc localhost 9876
   # or
   telnet localhost 9876
   ```
   Type:
   ```text
   PING
   STATUS
   HELP
   QUIT
   ```

---

### DEMO 3: Pure Java Servlet Programming
AutoDebug includes `AutoDebugRestServlet` (`@WebServlet`), demonstrating the complete standard Java Servlet lifecycle without reliance on external web frameworks.

1. **Servlet Lifecycle**:
   - `init(ServletConfig config)`: Reads initialization parameters, retrieves `ServletContext`, logs initialization.
   - `service(HttpServletRequest req, HttpServletResponse resp)`: Intercepts request, logs HTTP method and URI, delegates to `doGet`/`doPost`.
   - `doGet(...)` / `doPost(...)`: Parses path information, streams formatted JSON responses with appropriate HTTP headers (`application/json;charset=UTF-8`).
   - `destroy()`: Gracefully cleans up servlet resources.
2. **Endpoints**:
   - `GET /servlet/api/status`: System status, Java runtime, and memory metrics.
   - `GET /servlet/api/projects`: List of all registered projects.
   - `POST /servlet/api/scan`: Trigger an automated scan (`{"projectPath": "demo_project"}`).
   - `GET /servlet/api/scans`: List all scan sessions.
   - `GET /servlet/api/issues`: List detected bugs.
   - `POST /servlet/api/repair/{sessionId}`: Run automatic repairs on a session.
   - `POST /servlet/api/verify/{sessionId}`: Run verification tests on repaired code.
3. **Testing via cURL**:
   ```bash
   curl -X GET http://localhost:8080/servlet/api/status
   curl -X GET http://localhost:8080/servlet/api/projects
   curl -X POST http://localhost:8080/servlet/api/scan \
        -H "Content-Type: application/json" \
        -d "{\"projectPath\":\"demo_project\"}"
   ```

---

## 🛡️ Autonomous Repair & Verification Engine

AutoDebug's repair subsystem operates safely without risking user code corruption:
1. **Isolated Working Copy**: All repairs occur in an isolated temporary directory (`Temp/autodebug-repaired-...`). Original files are never modified in place unless explicitly saved.
2. **Deterministic AST Strategies**:
   - **EmptyCatchRepairStrategy**: Injects proper diagnostic logging (`e.printStackTrace()`) into empty catch blocks.
   - **StringComparisonRepairStrategy**: Converts risky reference comparisons (`role == "ADMIN"`) into safe null-safe equals comparisons (`"ADMIN".equals(role)`).
   - **ResourceLeakRepairStrategy**: Fixes unclosed streams (`FileInputStream`, `BufferedReader`) using try-with-resources.
3. **Maven Verification Engine**:
   - Spawns isolated Maven processes (`mvn test-compile`, `mvn test`).
   - Measures real process exit codes (`0 = PASS`, `!= 0 = FAIL`).
   - Distinguishes compilation failures from test assertion failures.
   - Repairs are only certified as `VERIFIED` when the build passes cleanly.

---

## 📁 Project Structure

```
autodebug_repair/
├── config/
│   └── database.properties        # MySQL and H2 database configuration
├── demo_project/                  # Testbed project with deliberate bugs
├── schema.sql                     # Full relational DDL schema
├── pom.xml                        # Maven dependencies and build plugins
├── src/
│   ├── main/
│   │   ├── java/com/autodebug/
│   │   │   ├── AutoDebugApp.java              # Main CLI / GUI / Web bootstrap
│   │   │   ├── database/                      # JDBC DAOs & DatabaseManager
│   │   │   │   ├── DatabaseManager.java       # Connection pool & transactions
│   │   │   │   ├── ProjectDAO.java            # Projects CRUD
│   │   │   │   ├── ScanSessionDAO.java        # Scan sessions CRUD
│   │   │   │   ├── BugIssueDAO.java           # Bug issues CRUD
│   │   │   │   ├── RepairRecordDAO.java       # Repair records CRUD
│   │   │   │   └── VerificationRecordDAO.java # Verification records CRUD
│   │   │   ├── detector/                      # JavaParser AST bug detectors
│   │   │   ├── model/                         # Core domain models
│   │   │   ├── net/                           # TCP Socket Server & Client
│   │   │   │   ├── AutoDebugServer.java       # Multi-threaded ServerSocket
│   │   │   │   └── AutoDebugClient.java       # Line-oriented TCP Client
│   │   │   ├── repair/                        # Isolated code repair engine
│   │   │   ├── scanner/                       # Project file tree scanner
│   │   │   ├── ui/                            # Swing Desktop GUI Dashboard
│   │   │   │   └── MainDashboard.java         # GUI with Sockets Tab & JDBC dialog
│   │   │   ├── verification/                  # Maven process verification
│   │   │   └── web/                           # Servlets and Spring Boot controllers
│   │   │       ├── AutoDebugWebApplication.java
│   │   │       └── servlet/
│   │   │           └── AutoDebugRestServlet.java # Pure HttpServlet implementation
│   │   └── resources/
│   │       └── schema.sql
│   └── test/                                  # 67 Unit and Integration Tests
│       └── java/com/autodebug/
│           ├── database/JdbcDatabaseTest.java # JDBC CRUD & transaction tests
│           ├── net/NetworkingTest.java        # Live Socket protocol tests
│           ├── web/ServletApiTest.java        # Pure Servlet API lifecycle tests
│           └── ... (repair, detector, scanner, model tests)
```

---

## 📊 Summary of Evaluation Deliverables

1. **All 67 tests passing** via `mvn test` (covering JDBC, Sockets, Servlets, Detectors, Repairs, and Verification).
2. **Zero code loss or regressions**; existing detectors, repair patterns, and UI are fully preserved.
3. **Interactive Demonstrations**:
   - One-click socket communication via the desktop GUI **"Sockets"** tab.
   - One-click database health check via **File -> JDBC Database Status & Inspector...**.
   - Pure Java Servlet HTTP endpoints accessible via browser, curl, or automated test suite.

