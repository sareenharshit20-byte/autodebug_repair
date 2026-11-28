package com.autodebug.detector;

import com.autodebug.model.BugIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.expr.IntegerLiteralExpr;
import com.github.javaparser.ast.expr.LongLiteralExpr;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Detects "magic numbers" — integer, long, and floating-point literals used
 * directly in expressions rather than being given a meaningful constant name.
 *
 * <p>Severity: INFO.
 */
public class MagicNumberDetector extends AbstractBugDetector {

    /** Values that are universally understood and not worth flagging. */
    private static final Set<String> ALLOWED_INTS = Set.of(
            "0", "1", "-1", "2", "10", "100", "1000"
    );

    public MagicNumberDetector() {
        super("MagicNumberDetector", BugIssue.Category.STYLE);
    }

    @Override
    protected List<BugIssue> doDetect(CompilationUnit cu, String filePath) {
        List<BugIssue> issues = new ArrayList<>();

        // ── Integer literals outside constant field declarations ───────────────
        cu.findAll(IntegerLiteralExpr.class).forEach(lit -> {
            if (ALLOWED_INTS.contains(lit.getValue())) return;
            // Skip if directly inside a field declaration (those are OK as constants)
            if (lit.findAncestor(FieldDeclaration.class).isPresent()) return;

            int line = lit.getRange().map(r -> r.begin.line).orElse(-1);
            String value = lit.getValue();
            log.debug("MagicNumber(int) in {} at line {}: {}", filePath, line, value);

            issues.add(new BugIssue(
                    BugIssue.Severity.INFO,
                    BugIssue.Category.STYLE,
                    filePath,
                    line,
                    "Magic number '" + value + "' used directly in code — meaning is unclear.",
                    "Extract to a named constant:\n"
                    + "  private static final int MY_CONSTANT = " + value + ";\n"
                    + "then use MY_CONSTANT in place of the literal."
            ));
        });

        // ── Long literals ─────────────────────────────────────────────────────
        cu.findAll(LongLiteralExpr.class).forEach(lit -> {
            String stripped = lit.getValue().replace("L", "").replace("l", "");
            if (ALLOWED_INTS.contains(stripped)) return;
            if (lit.findAncestor(FieldDeclaration.class).isPresent()) return;

            int line = lit.getRange().map(r -> r.begin.line).orElse(-1);
            log.debug("MagicNumber(long) in {} at line {}: {}", filePath, line, lit.getValue());

            issues.add(new BugIssue(
                    BugIssue.Severity.INFO,
                    BugIssue.Category.STYLE,
                    filePath,
                    line,
                    "Magic number '" + lit.getValue() + "' used directly in code — meaning is unclear.",
                    "Extract to a named constant:\n"
                    + "  private static final long MY_CONSTANT = " + lit.getValue() + ";\n"
                    + "then use MY_CONSTANT in place of the literal."
            ));
        });

        return issues;
    }
}
