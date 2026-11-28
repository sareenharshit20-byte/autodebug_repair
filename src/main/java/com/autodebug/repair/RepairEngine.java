package com.autodebug.repair;

import com.autodebug.model.BugIssue;
import com.autodebug.model.BugReport;

/**
 * Contract for an automated repair engine.
 *
 * <p>Implementations receive a populated {@link BugReport}, attempt to
 * apply fixes for each {@link BugIssue}, and mark repaired items via
 * {@link BugIssue#setRepaired(boolean)}.
 *
 * <p><b>STATUS: PLACEHOLDER — not yet implemented.</b>
 */
public interface RepairEngine {

    /**
     * Attempts to repair all issues in the given report.
     *
     * @param report   the report produced by a previous scan
     * @param listener receives progress callbacks during repair
     * @return         a summary of repair results
     */
    RepairResult repair(BugReport report, RepairProgressListener listener);

    // ── Nested types ─────────────────────────────────────────────────────────

    /** Summary of a repair run. */
    record RepairResult(int attempted, int succeeded, int failed) {
        public String summary() {
            return String.format("Attempted: %d | Succeeded: %d | Failed: %d",
                    attempted, succeeded, failed);
        }
    }

    /** Receives progress notifications during repair. */
    @FunctionalInterface
    interface RepairProgressListener {
        /**
         * Called after each repair attempt.
         *
         * @param issue     the issue just processed
         * @param succeeded whether the repair was applied successfully
         */
        void onRepairAttempt(BugIssue issue, boolean succeeded);
    }
}
