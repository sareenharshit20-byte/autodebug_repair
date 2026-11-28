package com.autodebug.collection;

import com.autodebug.model.BugIssue;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Demonstrates the {@link Set} interface (uniqueness, duplicate suppression, set operations) from Section A.
 *
 * <p>Uses a {@link LinkedHashSet} to track unique bug issue signatures across files and
 * scan runs, preventing duplicate reporting and calculating differential scan results.
 */
public class IssueSignatureSet {

    private final Set<String> signatures;

    public IssueSignatureSet() {
        this.signatures = new LinkedHashSet<>();
    }

    public IssueSignatureSet(Collection<BugIssue> issues) {
        this.signatures = new LinkedHashSet<>();
        if (issues != null) {
            for (BugIssue issue : issues) {
                add(issue);
            }
        }
    }

    /**
     * Generates a deterministic signature string identifying a bug occurrence.
     */
    public static String computeSignature(BugIssue issue) {
        Objects.requireNonNull(issue, "issue cannot be null");
        String normalizedFile = issue.getFilePath() != null ? issue.getFilePath().replace('\\', '/') : "";
        return normalizedFile + ":" + issue.getLineNumber() + ":" + issue.getCategory() + ":" + issue.getDescription().trim();
    }

    /**
     * Adds an issue signature if not already present.
     *
     * @return true if the issue was newly added (not a duplicate)
     */
    public synchronized boolean add(BugIssue issue) {
        return signatures.add(computeSignature(issue));
    }

    /**
     * Checks if an issue has already been registered in this set.
     */
    public synchronized boolean contains(BugIssue issue) {
        return signatures.contains(computeSignature(issue));
    }

    /**
     * Filters a list of issues, returning only those not already in this signature set.
     */
    public synchronized List<BugIssue> filterDuplicates(List<BugIssue> candidates) {
        if (candidates == null) {
            return Collections.emptyList();
        }
        return candidates.stream()
                .filter(this::add)
                .collect(Collectors.toList());
    }

    /**
     * Finds issues in {@code currentIssues} that did not exist in this baseline set (new issues).
     */
    public synchronized List<BugIssue> findNewIssues(List<BugIssue> currentIssues) {
        if (currentIssues == null) {
            return Collections.emptyList();
        }
        return currentIssues.stream()
                .filter(issue -> !signatures.contains(computeSignature(issue)))
                .collect(Collectors.toList());
    }

    public synchronized int size() {
        return signatures.size();
    }

    public synchronized boolean isEmpty() {
        return signatures.isEmpty();
    }

    public synchronized void clear() {
        signatures.clear();
    }

    public synchronized Set<String> getSignatures() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(signatures));
    }
}

