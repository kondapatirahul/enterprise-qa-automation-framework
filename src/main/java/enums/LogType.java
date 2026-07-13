package enums;

/**
 * Represents the supported log entry types used in Extent Reports.
 *
 * <p>Maps directly to {@link com.aventstack.extentreports.Status} values
 * but decouples the framework's internal API from the Extent library,
 * so callers never import Extent classes directly.</p>
 */
public enum LogType {

    /** Test step or assertion passed. */
    PASS,

    /** Test step or assertion failed. */
    FAIL,

    /** Test was skipped before execution. */
    SKIP,

    /** Informational log entry — no pass/fail implication. */
    INFO,

    /** Non-fatal warning — test continues but something unexpected occurred. */
    WARNING
}
