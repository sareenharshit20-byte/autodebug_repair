package com.autodebug.repair.strategy;

import com.autodebug.model.BugIssue;
import com.autodebug.model.RepairChange;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.stmt.CatchClause;
import com.github.javaparser.ast.stmt.EmptyStmt;
import com.github.javaparser.ast.stmt.Statement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Strategy to repair empty {@code catch} blocks by injecting
 * {@code <param>.printStackTrace();} to avoid silent exception swallowing.
 */
public class EmptyCatchRepairStrategy implements RepairStrategy {

    private static final Logger log = LoggerFactory.getLogger(EmptyCatchRepairStrategy.class);

    @Override
    public String getName() {
        return "EmptyCatchRepairStrategy";
    }

    @Override
    public boolean canRepair(BugIssue issue) {
        return issue != null
                && issue.getCategory() == BugIssue.Category.UNHANDLED_EXCEPTION
                && issue.getDescription() != null
                && issue.getDescription().contains("Empty catch block");
    }

    @Override
    public Optional<RepairChange> applyRepair(CompilationUnit cu, BugIssue issue, Path isolatedFile) {
        int targetLine = issue.getLineNumber();
        List<CatchClause> catches = cu.findAll(CatchClause.class);

        for (CatchClause cc : catches) {
            int line = cc.getRange().map(r -> r.begin.line).orElse(-1);
            if (targetLine > 0 && Math.abs(line - targetLine) > 2) {
                continue;
            }

            boolean isEmpty = cc.getBody().isEmpty()
                    || cc.getBody().getStatements().isEmpty()
                    || (cc.getBody().getStatements().size() == 1
                    && cc.getBody().getStatements().get(0) instanceof EmptyStmt);

            if (!isEmpty) continue;

            String originalSnippet = cc.toString();
            String paramName = cc.getParameter().getNameAsString();
            Statement printStmt = StaticJavaParser.parseStatement(paramName + ".printStackTrace();");

            cc.getBody().getStatements().clear();
            cc.getBody().addStatement(printStmt);

            RepairChange change = new RepairChange(
                    issue.getId(),
                    isolatedFile.toString(),
                    line,
                    "Added " + paramName + ".printStackTrace() to prevent swallowing exception",
                    originalSnippet,
                    cc.toString()
            );

            log.info("Repaired empty catch at line {}: added {}.printStackTrace()", line, paramName);
            return Optional.of(change);
        }

        return Optional.empty();
    }
}

