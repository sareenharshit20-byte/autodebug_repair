package com.autodebug.scanner;

import com.autodebug.model.BugReport;

import java.nio.file.Path;

/**
 * Contract for a project scanner.
 *
 * <p>Implementations walk the project directory tree, parse Java source
 * files, and delegate to registered {@code BugDetector} instances.
 *
 * <p><b>STATUS: PLACEHOLDER — not yet implemented.</b>
 */
public interface ProjectScanner {

    /**
     * Scans the given project root and returns a populated {@link BugReport}.
     *
     * @param projectRoot  absolute path to the Maven / Gradle project root
     * @param listener     receives progress callbacks during the scan
     * @return             a fully populated report (never {@code null})
     * @throws ScanException if the directory cannot be read or parsed
     */
    BugReport scan(Path projectRoot, ScanProgressListener listener) throws ScanException;

    // ── Nested types ─────────────────────────────────────────────────────────

    /** Receives progress notifications during a scan. */
    @FunctionalInterface
    interface ScanProgressListener {
        /**
         * Called after each file has been processed.
         *
         * @param fileName   simple name of the file just processed
         * @param processed  number of files processed so far
         * @param total      total number of files to process
         */
        void onProgress(String fileName, int processed, int total);
    }

    /** Thrown when the scanner encounters an unrecoverable error. */
    class ScanException extends Exception {
        public ScanException(String message)            { super(message); }
        public ScanException(String message, Throwable cause) { super(message, cause); }
    }
}
