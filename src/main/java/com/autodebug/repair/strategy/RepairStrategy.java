package com.autodebug.repair.strategy;

import com.autodebug.model.BugIssue;
import com.autodebug.model.RepairChange;
import com.github.javaparser.ast.CompilationUnit;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Strategy interface for repairing a specific category or pattern of code defect.
 *
 * <p>Each strategy encapsulates detection matching, AST transformation,
 * and change recording for one specific type of bug.
 */
public interface RepairStrategy {

    /**
     * Determines whether this strategy can safely repair the given issue.
     *
     * @param issue the detected issue
     * @return {@code true} if this strategy supports this issue pattern
     */
    boolean canRepair(BugIssue issue);

    /**
     * Applies the repair transformation to the parsed AST of the isolated file.
     *
     * @param cu           the JavaParser CompilationUnit of the isolated copy
     * @param issue        the issue being repaired
     * @param isolatedFile the path to the isolated target file
     * @return an {@link Optional} containing the {@link RepairChange} if repair succeeded, or empty if skipped
     */
    Optional<RepairChange> applyRepair(CompilationUnit cu, BugIssue issue, Path isolatedFile);

    /**
     * Returns a descriptive name for this repair strategy.
     */
    String getName();
}

