package com.autodebug.collection;

import com.autodebug.model.BugIssue;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Demonstrates the {@link Iterator} interface from Section A.
 *
 * <p>Provides custom filtered traversal over a collection of {@link BugIssue}s,
 * allowing sequential access with predicates (such as filtering by severity, category,
 * or repair status).
 */
public class IssueFilterIterator implements Iterator<BugIssue> {

    private final Iterator<BugIssue> sourceIterator;
    private final Predicate<BugIssue> filterPredicate;
    private BugIssue nextElement;
    private boolean hasLoadedNext;

    public IssueFilterIterator(Iterable<BugIssue> issues, Predicate<BugIssue> filterPredicate) {
        Objects.requireNonNull(issues, "issues must not be null");
        this.sourceIterator = issues.iterator();
        this.filterPredicate = filterPredicate != null ? filterPredicate : issue -> true;
        this.hasLoadedNext = false;
    }

    public IssueFilterIterator(Iterable<BugIssue> issues, BugIssue.Severity severityFilter) {
        this(issues, severityFilter == null ? null : issue -> issue.getSeverity() == severityFilter);
    }

    public IssueFilterIterator(Iterable<BugIssue> issues, BugIssue.Category categoryFilter) {
        this(issues, categoryFilter == null ? null : issue -> issue.getCategory() == categoryFilter);
    }

    @Override
    public boolean hasNext() {
        if (hasLoadedNext) {
            return true;
        }
        while (sourceIterator.hasNext()) {
            BugIssue candidate = sourceIterator.next();
            if (filterPredicate.test(candidate)) {
                nextElement = candidate;
                hasLoadedNext = true;
                return true;
            }
        }
        return false;
    }

    @Override
    public BugIssue next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more filtered issues available");
        }
        hasLoadedNext = false;
        BugIssue result = nextElement;
        nextElement = null;
        return result;
    }

    @Override
    public void remove() {
        throw new UnsupportedOperationException("Removal is not supported by IssueFilterIterator");
    }
}

