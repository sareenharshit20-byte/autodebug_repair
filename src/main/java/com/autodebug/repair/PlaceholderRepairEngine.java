package com.autodebug.repair;

import com.autodebug.model.BugReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Legacy repair engine wrapper that delegates to {@link DefaultRepairEngine}.
 *
 * <p>Retained for backwards compatibility with any external callers or configurations.
 */
public class PlaceholderRepairEngine implements RepairEngine {

    private static final Logger log = LoggerFactory.getLogger(PlaceholderRepairEngine.class);
    private final DefaultRepairEngine delegate = new DefaultRepairEngine();

    @Override
    public RepairResult repair(BugReport report, RepairProgressListener listener) {
        log.info("PlaceholderRepairEngine delegating to DefaultRepairEngine for actual repairs");
        return delegate.repair(report, listener);
    }
}
