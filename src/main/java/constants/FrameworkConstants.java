package constants;

/**
 * Central repository for all framework-wide constants.
 *
 * <p>Eliminates magic strings and numbers scattered across the codebase.
 * All fields are {@code public static final} — this class must never be instantiated.</p>
 */
public final class FrameworkConstants {

    private FrameworkConstants() {}

    // ── Config keys ────────────────────────────────────────────────────────────

    /** Property key for the target browser. */
    public static final String KEY_BROWSER = "browser";

    /** Property key for headless mode toggle. */
    public static final String KEY_HEADLESS = "headless";

    /** Property key for window maximise toggle. */
    public static final String KEY_MAXIMIZE = "browser.maximize";

    /** Property key for the application base URL. */
    public static final String KEY_APP_URL = "app.url";

    /** Property key for the target environment. */
    public static final String KEY_ENVIRONMENT = "environment";

    /** Property key for implicit wait duration (seconds). */
    public static final String KEY_IMPLICIT_WAIT = "implicit.wait";

    /** Property key for explicit wait duration (seconds). */
    public static final String KEY_EXPLICIT_WAIT = "explicit.wait";

    /** Property key for page load timeout (seconds). */
    public static final String KEY_PAGE_LOAD_TIMEOUT = "page.load.timeout";

    /** Property key for screenshot-on-failure toggle. */
    public static final String KEY_SCREENSHOT_ON_FAILURE = "screenshot.on.failure";

    /** Property key for screenshot-on-pass toggle. */
    public static final String KEY_SCREENSHOT_ON_PASS = "screenshot.on.pass";

    /** Property key for the screenshot output directory. */
    public static final String KEY_SCREENSHOT_DIR = "screenshot.dir";

    /** Property key for the Extent Reports output directory. */
    public static final String KEY_EXTENT_REPORT_DIR = "extent.report.dir";

    /** Property key for the Extent Reports file name prefix. */
    public static final String KEY_EXTENT_REPORT_NAME = "extent.report.name";

    /** Property key for the retry count on test failure. */
    public static final String KEY_RETRY_COUNT = "retry.count";

    // ── Default values ─────────────────────────────────────────────────────────

    /** Default browser when the property is absent. */
    public static final String DEFAULT_BROWSER = "chrome";

    /** Default environment when the property is absent. */
    public static final String DEFAULT_ENVIRONMENT = "qa";

    /** Default implicit wait in seconds. */
    public static final int DEFAULT_IMPLICIT_WAIT = 10;

    /** Default explicit wait in seconds. */
    public static final int DEFAULT_EXPLICIT_WAIT = 20;

    /** Default page load timeout in seconds. */
    public static final int DEFAULT_PAGE_LOAD_TIMEOUT = 30;

    /** Default retry count for flaky tests. */
    public static final int DEFAULT_RETRY_COUNT = 1;

    // ── Resource paths ─────────────────────────────────────────────────────────

    /** Classpath location of the main configuration file. */
    public static final String CONFIG_FILE_PATH = "config.properties";

    /** Directory for captured screenshots (relative to project root). */
    public static final String SCREENSHOT_DIR = "screenshots";

    /** Directory for Extent HTML reports (relative to project root). */
    public static final String REPORTS_DIR = "reports";

    /** Directory for log files (relative to project root). */
    public static final String LOGS_DIR = "logs";

    // ── Date / Time formats ──────────────────────────────────────────────────────

    /** Date format used in reports and file names: {@code yyyy-MM-dd}. */
    public static final String DATE_FORMAT = "yyyy-MM-dd";

    /** Timestamp format used for screenshot file names: {@code yyyy-MM-dd_HH-mm-ss-SSS}. */
    public static final String TIMESTAMP_FORMAT = "yyyy-MM-dd_HH-mm-ss-SSS";

    /** Date-time format used in Extent Reports: {@code yyyy-MM-dd HH:mm:ss}. */
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    // ── Random data ────────────────────────────────────────────────────────────

    /** Email domain used by {@code RandomDataGenerator}. */
    public static final String RANDOM_EMAIL_DOMAIN = "testmail.qa";

    /** Minimum length for generated passwords. */
    public static final int PASSWORD_MIN_LENGTH = 12;

    // ── Browser arguments ──────────────────────────────────────────────────────

    /** Chrome/Edge argument to disable the automation info-bar. */
    public static final String ARG_DISABLE_INFOBARS = "--disable-infobars";

    /** Chrome/Edge argument to disable extensions. */
    public static final String ARG_DISABLE_EXTENSIONS = "--disable-extensions";

    /** Chrome/Edge argument to disable GPU rendering (useful in headless/CI). */
    public static final String ARG_DISABLE_GPU = "--disable-gpu";

    /** Chrome/Edge argument for a fixed window size in headless mode. */
    public static final String ARG_WINDOW_SIZE = "--window-size=1920,1080";

    /** Chrome/Edge argument for incognito / private browsing. */
    public static final String ARG_INCOGNITO_CHROME = "--incognito";

    /** Edge argument for InPrivate browsing. */
    public static final String ARG_INPRIVATE_EDGE = "--inprivate";

    /** Firefox argument for headless mode. */
    public static final String ARG_HEADLESS_FIREFOX = "-headless";

    /** Firefox preference key to disable the password manager popup. */
    public static final String FF_PREF_SIGNON_AUTOFILL = "signon.autofillForms";

    // ── Extent Reports ───────────────────────────────────────────────────────────

    /** Display name of the Extent Report suite. */
    public static final String EXTENT_REPORT_TITLE = "Enterprise QA Automation Report";

    /** Default file name prefix for Extent HTML reports. */
    public static final String EXTENT_REPORT_NAME_DEFAULT = "TestExecutionReport";

    /** System info key for the browser name shown in Extent Reports. */
    public static final String EXTENT_SYS_BROWSER = "Browser";

    /** System info key for the environment name shown in Extent Reports. */
    public static final String EXTENT_SYS_ENV = "Environment";

    /** System info key for the OS name shown in Extent Reports. */
    public static final String EXTENT_SYS_OS = "OS";

    /** System info key for the Java version shown in Extent Reports. */
    public static final String EXTENT_SYS_JAVA = "Java Version";

    /** System info key for the user running the suite. */
    public static final String EXTENT_SYS_USER = "Executed By";
}
