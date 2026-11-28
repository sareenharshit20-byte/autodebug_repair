package com.autodebug.verifier;

import com.autodebug.model.BugReport;

/**
 * Contract for a post-repair verification engine.
 *
 * <p>After repairs are applied the verifier re-compiles (or re-tests) the
 * project to confirm correctness.  Results feed back into the UI dashboard.
 *
 * <p><b>STATUS: PLACEHOLDER — not yet implemented.</b>
 */
public interface VerificationEngine {

    /**
     * Verifies the project after repairs have been applied.
     *
     * @param report the same report that was passed to the repair engine
     * @return       a verification result
     */
    VerificationResult verify(BugReport report);

    // ── Nested types ─────────────────────────────────────────────────────────

    /** Outcome of a verification run. */
    record VerificationResult(
            boolean compilationPassed,
            boolean testsPassed,
            int testTotal,
            int testFailed,
            String details
    ) {
        public boolean isFullyVerified() { return compilationPassed && testsPassed; }
    }
}
