package com.autodebug.model;

/**
 * Details of an individual code change applied by the repair engine.
 *
 * @param issueId         ID of the corresponding BugIssue
 * @param filePath        path of the repaired file in the isolated working directory
 * @param lineNumber      original line number of the issue
 * @param description     description of what was repaired
 * @param originalSnippet original code snippet before repair
 * @param repairedSnippet repaired code snippet
 */
public record RepairChange(
        String issueId,
        String filePath,
        int lineNumber,
        String description,
        String originalSnippet,
        String repairedSnippet
) {}

