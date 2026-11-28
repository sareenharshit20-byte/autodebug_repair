package com.autodebug.web;

import com.autodebug.database.DatabaseManager;
import com.autodebug.web.spring.AutoDebugApiController;
import com.autodebug.web.spring.AutoDebugWebApplication;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;

import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = AutoDebugWebApplication.class)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:autodebug_test;MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=update",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class SpringBootWebTest {

    static {
        System.setProperty("autodebug.db.url", "jdbc:h2:mem:autodebug_test;MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1");
        System.setProperty("autodebug.db.user", "sa");
        System.setProperty("autodebug.db.password", "");
    }

    @BeforeAll
    static void setupDatabase() {
        DatabaseManager.resetInstance();
    }

    @Autowired
    private AutoDebugApiController apiController;

    @Test
    @DisplayName("Spring Boot: Context loads and REST health endpoint returns UP")
    void testHealthEndpoint() {
        assertNotNull(apiController);
        Map<String, Object> health = apiController.health();
        assertEquals("UP", health.get("status"));
        assertEquals("AutoDebug Engine", health.get("service"));
    }

    @Test
    @DisplayName("Spring Data JPA: Projects and Sessions querying via REST controller")
    void testProjectsAndSessionsQueries() {
        assertNotNull(apiController.getProjects());
        assertNotNull(apiController.getSessions());
    }

    @Test
    @DisplayName("REST API: Trigger scan on demo_project and persist entities via JPA")
    void testTriggerScanEndpoint() {
        Path demoPath = Path.of("demo_project").toAbsolutePath();
        ResponseEntity<Map<String, Object>> response = apiController.triggerScan(
                Map.of("projectPath", demoPath.toString())
        );

        assertTrue(response.getStatusCode().is2xxSuccessful());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertNotNull(body.get("sessionId"));
        assertEquals("demo_project", body.get("projectName"));
        assertTrue((Integer) body.get("filesScanned") >= 3);
    }
}

