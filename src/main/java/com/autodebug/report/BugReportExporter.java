package com.autodebug.report;

import com.autodebug.model.BugReport;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Serialises a {@link BugReport} to a JSON file.
 *
 * <p>Useful for persisting scan results between sessions or sharing them
 * with external tools.
 */
public class BugReportExporter {

    private static final Logger log = LoggerFactory.getLogger(BugReportExporter.class);
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .findAndRegisterModules(); // picks up JavaTimeModule for Instant

    /**
     * Exports the report to the given output path as a pretty-printed JSON file.
     *
     * @param report     the report to export
     * @param outputPath the target {@code .json} file path
     * @throws IOException if the file cannot be written
     */
    public void export(BugReport report, Path outputPath) throws IOException {
        log.info("Exporting bug report to: {}", outputPath);
        MAPPER.writeValue(outputPath.toFile(), buildPayload(report));
        log.info("Report exported successfully ({} issues)", report.getTotalIssues());
    }

    /** Returns a plain {@link java.util.Map} representation for serialisation. */
    private java.util.Map<String, Object> buildPayload(BugReport report) {
        java.util.Map<String, Object> payload = new java.util.LinkedHashMap<>();
        payload.put("projectName", report.getProjectName());
        payload.put("projectRoot", report.getProjectRoot() != null ? report.getProjectRoot().toString() : "");
        if (report.getRepairedRoot() != null) {
            payload.put("repairedRoot", report.getRepairedRoot().toString());
        }
        payload.put("scannedAt", report.getScannedAt().toString());
        payload.put("filesScanned", report.getFilesScanned());
        payload.put("scanDurationMs", report.getScanDurationMs());
        payload.put("totalIssues", report.getTotalIssues());
        payload.put("repairedCount", report.countRepaired());
        payload.put("verifiedCount", report.countVerified());
        payload.put("issuesBySeverity", report.countBySeverity());
        payload.put("appliedChanges", report.getAppliedChanges());
        payload.put("issues", report.getIssues());
        return payload;
    }
}
