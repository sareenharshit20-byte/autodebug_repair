package com.autodebug.repair.strategy;

import com.autodebug.model.BugIssue;
import com.autodebug.model.RepairChange;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.github.javaparser.ast.expr.UnaryExpr;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Strategy to repair string reference equality comparisons ({@code ==} or {@code !=})
 * with null-safe {@code .equals()} method invocations.
 */
public class StringComparisonRepairStrategy implements RepairStrategy {

    private static final Logger log = LoggerFactory.getLogger(StringComparisonRepairStrategy.class);

    @Override
    public String getName() {
        return "StringComparisonRepairStrategy";
    }

    @Override
    public boolean canRepair(BugIssue issue) {
        return issue != null
                && issue.getCategory() == BugIssue.Category.LOGIC_ERROR
                && issue.getDescription() != null
                && issue.getDescription().contains("String compared with");
    }

    @Override
    public Optional<RepairChange> applyRepair(CompilationUnit cu, BugIssue issue, Path isolatedFile) {
        int targetLine = issue.getLineNumber();
        List<BinaryExpr> candidates = cu.findAll(BinaryExpr.class);

        for (BinaryExpr expr : candidates) {
            int line = expr.getRange().map(r -> r.begin.line).orElse(-1);
            if (targetLine > 0 && Math.abs(line - targetLine) > 2) {
                continue;
            }

            BinaryExpr.Operator op = expr.getOperator();
            if (op != BinaryExpr.Operator.EQUALS && op != BinaryExpr.Operator.NOT_EQUALS) {
                continue;
            }

            boolean leftIsLit  = expr.getLeft() instanceof StringLiteralExpr;
            boolean rightIsLit = expr.getRight() instanceof StringLiteralExpr;

            if (!leftIsLit && !rightIsLit) continue;

            String originalSnippet = expr.toString();
            Expression literal = leftIsLit ? expr.getLeft() : expr.getRight();
            Expression other   = leftIsLit ? expr.getRight() : expr.getLeft();

            // Replace with null-safe literal.equals(other)
            MethodCallExpr equalsCall = new MethodCallExpr(
                    literal.clone(),
                    "equals",
                    new NodeList<>(other.clone())
            );

            Expression replacement = (op == BinaryExpr.Operator.EQUALS)
                    ? equalsCall
                    : new UnaryExpr(equalsCall, UnaryExpr.Operator.LOGICAL_COMPLEMENT);

            expr.replace(replacement);

            RepairChange change = new RepairChange(
                    issue.getId(),
                    isolatedFile.toString(),
                    line,
                    "Replaced reference equality ('" + op + "') with null-safe " + replacement,
                    originalSnippet,
                    replacement.toString()
            );

            log.info("Repaired string comparison at line {}: {} -> {}", line, originalSnippet, replacement);
            return Optional.of(change);
        }

        return Optional.empty();
    }
}

