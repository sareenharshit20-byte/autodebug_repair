package com.autodebug.web;

import com.autodebug.web.servlet.AutoDebugRestServlet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletConfig;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests verifying the Section D Servlet REST endpoints implemented via {@link AutoDebugRestServlet}.
 */
class ServletApiTest {

    private AutoDebugRestServlet servlet;

    @BeforeEach
    void setUp() throws Exception {
        System.setProperty("autodebug.db.url", "jdbc:h2:mem:autodebug_test;MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1");
        servlet = new AutoDebugRestServlet();
        servlet.init(new MockServletConfig("AutoDebugRestServlet"));
    }

    @Test
    @DisplayName("Servlet GET /status: returns HTTP 200 and system metadata")
    void testGetStatus() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/servlet/api/status");
        req.setPathInfo("/status");
        MockHttpServletResponse resp = new MockHttpServletResponse();

        servlet.service(req, resp);

        assertEquals(200, resp.getStatus());
        assertTrue(resp.getContentType().contains("application/json"));
        String json = resp.getContentAsString();
        assertTrue(json.contains("\"status\":\"UP\""));
        assertTrue(json.contains("AutoDebug Autonomous Repair Engine"));
    }

    @Test
    @DisplayName("Servlet GET /projects: returns HTTP 200 array")
    void testGetProjects() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/servlet/api/projects");
        req.setPathInfo("/projects");
        MockHttpServletResponse resp = new MockHttpServletResponse();

        servlet.service(req, resp);

        assertEquals(200, resp.getStatus());
        assertNotNull(resp.getContentAsString());
    }

    @Test
    @DisplayName("Servlet POST /scan: scans demo_project and returns HTTP 201 Created")
    void testPostScan() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/servlet/api/scan");
        req.setPathInfo("/scan");
        Path demo = Path.of("demo_project").toAbsolutePath();
        String jsonBody = "{\"projectPath\": \"" + demo.toString().replace("\\", "\\\\") + "\"}";
        req.setContent(jsonBody.getBytes());
        MockHttpServletResponse resp = new MockHttpServletResponse();

        servlet.service(req, resp);

        assertEquals(201, resp.getStatus());
        String json = resp.getContentAsString();
        assertTrue(json.contains("\"status\":\"SUCCESS\""));
        assertTrue(json.contains("sessionId"));
        assertTrue(json.contains("demo_project"));
    }

    @Test
    @DisplayName("Servlet GET unknown path: returns HTTP 404")
    void testUnknownEndpoint() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/servlet/api/unknown");
        req.setPathInfo("/unknown");
        MockHttpServletResponse resp = new MockHttpServletResponse();

        servlet.service(req, resp);

        assertEquals(404, resp.getStatus());
    }
}

