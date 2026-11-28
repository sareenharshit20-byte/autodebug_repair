package com.autodebug.verifier;

import com.autodebug.model.BugReport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DefaultVerificationEngine tests")
class DefaultVerificationEngineTest {

    private final DefaultVerificationEngine verifier = new DefaultVerificationEngine();

    @Test
    @DisplayName("Returns failure when report is null")
    void handlesNullReport() {
        VerificationEngine.VerificationResult res = verifier.verify(null);
        assertFalse(res.compilationPassed());
        assertFalse(res.isFullyVerified());
    }

    @Test
    @DisplayName("Returns failure when directory does not exist")
    void handlesNonExistentDirectory(@TempDir Path tmpDir) {
        BugReport report = new BugReport("test", tmpDir.resolve("missing"));
        VerificationEngine.VerificationResult res = verifier.verify(report);
        assertFalse(res.compilationPassed());
        assertFalse(res.isFullyVerified());
    }

    @Test
    @DisplayName("Verifies valid Java source files using javac")
    void verifiesValidJavaFiles(@TempDir Path tmpDir) throws IOException {
        Path javaFile = tmpDir.resolve("Valid.java");
        Files.writeString(javaFile, "public class Valid { public int foo() { return 42; } }");

        BugReport report = new BugReport("test", tmpDir);
        VerificationEngine.VerificationResult res = verifier.verify(report);

        assertTrue(res.compilationPassed(), "Valid Java code should pass compilation");
        assertTrue(res.isFullyVerified());
    }

    @Test
    @DisplayName("Detects syntax/compilation error in Java source files")
    void detectsCompilationFailure(@TempDir Path tmpDir) throws IOException {
        Path javaFile = tmpDir.resolve("Broken.java");
        Files.writeString(javaFile, "public class Broken { syntax error here !@# }");

        BugReport report = new BugReport("test", tmpDir);
        VerificationEngine.VerificationResult res = verifier.verify(report);

        assertFalse(res.compilationPassed(), "Invalid code should fail compilation");
        assertFalse(res.isFullyVerified());
        assertNotNull(res.details());
    }

    @Test
    @DisplayName("Verifies repairedRoot rather than projectRoot when repairedRoot is set")
    void verifiesRepairedRootPrecedence(@TempDir Path tmpDir) throws IOException {
        Path origDir = tmpDir.resolve("original");
        Path repDir  = tmpDir.resolve("repaired");
        Files.createDirectories(origDir);
        Files.createDirectories(repDir);

        // Original has broken code
        Files.writeString(origDir.resolve("Code.java"), "class Code { broken syntax here }");
        // Repaired has clean code
        Files.writeString(repDir.resolve("Code.java"), "class Code { int x = 1; }");

        BugReport report = new BugReport("test", origDir);
        report.setRepairedRoot(repDir);

        VerificationEngine.VerificationResult res = verifier.verify(report);

        assertTrue(res.compilationPassed(), "Should verify the repaired root which has valid code");
        assertTrue(res.isFullyVerified());
    }
}

