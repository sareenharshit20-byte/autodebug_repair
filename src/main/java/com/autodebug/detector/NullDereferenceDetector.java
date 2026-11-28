package com.autodebug.detector;

import com.autodebug.model.BugIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NullLiteralExpr;

import java.util.ArrayList;
import java.util.List;

/**
 * Detects high-risk null-pointer patterns.
 *
 * <p>Severity: CRITICAL.
 */
public class NullDereferenceDetector extends AbstractBugDetector {

    public NullDereferenceDetector() {
        super("NullDereferenceDetector", BugIssue.Category.NULL_POINTER);
    }

    @Override
    protected List<BugIssue> doDetect(CompilationUnit cu, String filePath) {
        List<BugIssue> issues = new ArrayList<>();

        // ── Pattern 1: null.method() — definite NPE ───────────────────────────
        cu.findAll(MethodCallExpr.class).forEach(call -> {
            call.getScope().ifPresent(scope -> {
                if (scope instanceof NullLiteralExpr) {
                    int line = call.getRange().map(r -> r.begin.line).orElse(-1);
                    log.debug("NullDeref (definite) in {} at line {}: {}", filePath, line, call);

                    issues.add(new BugIssue(
                            BugIssue.Severity.CRITICAL,
                            BugIssue.Category.NULL_POINTER,
                            filePath,
                            line,
                            "NullPointerException: method '" + call.getNameAsString()
                                    + "()' is called directly on a null literal.",
                            "Remove the null literal.  Ensure the object is properly initialised "
                            + "before calling '" + call.getNameAsString() + "()'."
                    ));
                }
            });
        });

        return issues;
    }
}
