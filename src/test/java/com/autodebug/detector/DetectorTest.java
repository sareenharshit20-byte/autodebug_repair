package com.autodebug.detector;

import com.autodebug.model.BugIssue;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the AST-based {@link BugDetector} implementations.
 *
 * <p>Each test parses a small Java snippet and verifies that the appropriate
 * detector finds (or does not find) expected issues.  No file system access
 * or Maven execution is required.
 */
@DisplayName("BugDetector implementations")
class DetectorTest {

    // ── EmptyCatchDetector ────────────────────────────────────────────────────

    @Nested
    @DisplayName("EmptyCatchDetector")
    class EmptyCatchDetectorTests {

        private final EmptyCatchDetector detector = new EmptyCatchDetector();

        @Test
        @DisplayName("Flags an empty catch block")
        void flagsEmptyCatch() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    class Foo {
                        void bar() {
                            try {
                                int x = 1;
                            } catch (Exception e) {
                                // nothing
                            }
                        }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertEquals(1, issues.size(), "Should find one empty catch");
            assertEquals(BugIssue.Severity.MEDIUM, issues.get(0).getSeverity());
            assertEquals(BugIssue.Category.UNHANDLED_EXCEPTION, issues.get(0).getCategory());
        }

        @Test
        @DisplayName("Does not flag a non-empty catch block")
        void ignoresNonEmptyCatch() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    class Foo {
                        void bar() {
                            try {
                                int x = 1;
                            } catch (Exception e) {
                                System.err.println(e.getMessage());
                            }
                        }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertTrue(issues.isEmpty(), "Should not flag non-empty catch");
        }

        @Test
        @DisplayName("Flags multiple empty catch blocks")
        void flagsMultipleEmptyCatches() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    class Foo {
                        void bar() {
                            try { int x = 1; } catch (NullPointerException e) {}
                            try { int y = 2; } catch (IllegalArgumentException e) {}
                        }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertEquals(2, issues.size(), "Should flag two empty catches");
        }
    }

    // ── NullDereferenceDetector ───────────────────────────────────────────────

    @Nested
    @DisplayName("NullDereferenceDetector")
    class NullDereferenceDetectorTests {

        private final NullDereferenceDetector detector = new NullDereferenceDetector();

        @Test
        @DisplayName("Flags method called on null literal")
        void flagsNullDotMethod() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    class Foo {
                        void bar() {
                            String s = null.toString();
                        }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertEquals(1, issues.size());
            assertEquals(BugIssue.Severity.CRITICAL, issues.get(0).getSeverity());
            assertEquals(BugIssue.Category.NULL_POINTER, issues.get(0).getCategory());
        }

        @Test
        @DisplayName("Does not flag normal method calls")
        void ignoresNormalCalls() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    class Foo {
                        void bar() {
                            String s = "hello";
                            int len = s.length();
                        }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertTrue(issues.isEmpty());
        }
    }

    // ── StringComparisonDetector ──────────────────────────────────────────────

    @Nested
    @DisplayName("StringComparisonDetector")
    class StringComparisonDetectorTests {

        private final StringComparisonDetector detector = new StringComparisonDetector();

        @Test
        @DisplayName("Flags string compared with ==")
        void flagsStringEqualsEquals() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    class Foo {
                        boolean bar(String s) {
                            return s == "hello";
                        }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertEquals(1, issues.size());
            assertEquals(BugIssue.Severity.HIGH, issues.get(0).getSeverity());
            assertEquals(BugIssue.Category.LOGIC_ERROR, issues.get(0).getCategory());
        }

        @Test
        @DisplayName("Flags string compared with !=")
        void flagsStringNotEquals() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    class Foo {
                        boolean bar(String s) {
                            return s != "world";
                        }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertEquals(1, issues.size());
        }

        @Test
        @DisplayName("Does not flag null == str (common null-check idiom)")
        void allowsNullComparison() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    class Foo {
                        boolean bar(String s) {
                            return s == null;
                        }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertTrue(issues.isEmpty(), "null == str is a valid null-check, not a string comparison bug");
        }

        @Test
        @DisplayName("Does not flag integer == comparison")
        void ignoresIntComparison() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    class Foo {
                        boolean bar(int x) {
                            return x == 42;
                        }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertTrue(issues.isEmpty());
        }
    }

    // ── MagicNumberDetector ───────────────────────────────────────────────────

    @Nested
    @DisplayName("MagicNumberDetector")
    class MagicNumberDetectorTests {

        private final MagicNumberDetector detector = new MagicNumberDetector();

        @Test
        @DisplayName("Flags a non-trivial magic number")
        void flagsMagicNumber() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    class Foo {
                        void bar() {
                            int seconds = 86400;
                        }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertEquals(1, issues.size());
            assertEquals(BugIssue.Severity.INFO, issues.get(0).getSeverity());
        }

        @Test
        @DisplayName("Does not flag allowed literals (0, 1, -1)")
        void allowsBenignLiterals() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    class Foo {
                        void bar() {
                            int a = 0;
                            int b = 1;
                            int c = -1;
                        }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertTrue(issues.isEmpty(), "Benign literals should not be flagged");
        }

        @Test
        @DisplayName("Does not flag numeric literals inside field declarations")
        void allowsConstantFields() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    class Foo {
                        private static final int TIMEOUT = 30000;
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertTrue(issues.isEmpty(), "Numeric literal in a constant field is fine");
        }
    }

    // ── ResourceLeakDetector ─────────────────────────────────────────────────

    @Nested
    @DisplayName("ResourceLeakDetector")
    class ResourceLeakDetectorTests {

        private final ResourceLeakDetector detector = new ResourceLeakDetector();

        @Test
        @DisplayName("Flags FileInputStream created outside try-with-resources")
        void flagsLeakedStream() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    import java.io.*;
                    class Foo {
                        void bar() throws IOException {
                            FileInputStream fis = new FileInputStream("file.txt");
                            fis.read();
                        }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertEquals(1, issues.size());
            assertEquals(BugIssue.Severity.HIGH, issues.get(0).getSeverity());
            assertEquals(BugIssue.Category.RESOURCE_LEAK, issues.get(0).getCategory());
        }

        @Test
        @DisplayName("Does not flag FileInputStream inside try-with-resources")
        void allowsTryWithResources() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    import java.io.*;
                    class Foo {
                        void bar() throws IOException {
                            try (FileInputStream fis = new FileInputStream("file.txt")) {
                                fis.read();
                            }
                        }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertTrue(issues.isEmpty(), "try-with-resources properly closes resources");
        }
    }

    // ── ParseErrorDetector ────────────────────────────────────────────────────

    @Nested
    @DisplayName("ParseErrorDetector")
    class ParseErrorDetectorTests {

        private final ParseErrorDetector detector = new ParseErrorDetector();

        @Test
        @DisplayName("Clean file produces no parse-error issues")
        void cleanFile() {
            CompilationUnit cu = StaticJavaParser.parse("""
                    class Foo {
                        int bar() { return 42; }
                    }
                    """);
            List<BugIssue> issues = detector.detect(cu, "Foo.java");
            assertTrue(issues.isEmpty(), "No parse errors expected for valid Java");
        }
    }
}
