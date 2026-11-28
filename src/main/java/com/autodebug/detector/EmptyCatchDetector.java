package com.autodebug.detector;

import com.autodebug.model.BugIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.stmt.CatchClause;
import com.github.javaparser.ast.stmt.EmptyStmt;

import java.util.ArrayList;
import java.util.List;

/**
 * Detects empty {@code catch} blocks — a common anti-pattern that silently
 * swallows exceptions and makes debugging very difficult.
 *
 * <p>Severity: MEDIUM.
 */
public class EmptyCatchDetector extends AbstractBugDetector {

    public EmptyCatchDetector() {
        super("EmptyCatchDetector", BugIssue.Category.UNHANDLED_EXCEPTION);
    }

    @Override
    protected List<BugIssue> doDetect(CompilationUnit cu, String filePath) {
        List<BugIssue> issues = new ArrayList<>();

        cu.findAll(CatchClause.class).forEach(catchClause -> {
            boolean isEmpty = catchClause.getBody().isEmpty()
                    || catchClause.getBody().getStatements().isEmpty()
                    || (catchClause.getBody().getStatements().size() == 1
                        && catchClause.getBody().getStatements().get(0) instanceof EmptyStmt);

            if (isEmpty) {
                int line = catchClause.getRange()
                        .map(r -> r.begin.line)
                        .orElse(-1);

                String exceptionType = catchClause.getParameter().getTypeAsString();
                log.debug("EmptyCatch in {} at line {}: catch({})", filePath, line, exceptionType);

                issues.add(new BugIssue(
                        BugIssue.Severity.MEDIUM,
                        BugIssue.Category.UNHANDLED_EXCEPTION,
                        filePath,
                        line,
                        "Empty catch block for '" + exceptionType
                                + "' — exception is silently swallowed, making bugs hard to diagnose.",
                        "At minimum, log the exception: LOG.error(\"Unexpected exception\", e);\n"
                        + "Better: re-throw as a RuntimeException, or handle the error explicitly."
                ));
            }
        });

        return issues;
    }
}
