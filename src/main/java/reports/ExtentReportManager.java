package reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import config.ConfigReader;
import constants.FrameworkConstants;
import enums.LogType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utilities.DateUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Manages the lifecycle of Extent Reports for the entire test suite.
 *
 * <h2>Thread Safety</h2>
 * <ul>
 *   <li>One {@link ExtentReports} instance is shared across the suite (suite-scoped).</li>
 *   <li>One {@link ExtentTest} per thread is stored in a {@link ThreadLocal},
 *       making all {@code log*()} calls parallel-safe with no locking.</li>
 * </ul>
 *
 * <h2>Lifecycle</h2>
 * <ol>
 *   <li>{@link #init()} — called once by {@code ISuiteListener.onStart()}</li>
 *   <li>{@link #createTest(String, String)} — called per test by {@code ITestListener.onTestStart()}</li>
 *   <li>{@code log*()} methods — called during test execution</li>
 *   <li>{@link #flush()} — called once by {@code ISuiteListener.onFinish()}</li>
 * </ol>
 *
 * <p>This class must never be instantiated.</p>
 */
public final class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);

    /** Single suite-scoped ExtentReports instance. Volatile for safe publication across threads. */
    private static volatile ExtentReports extentReports;

    /** One ExtentTest node per thread — never shared. */
    private static final ThreadLocal<ExtentTest> extentTestHolder = new ThreadLocal<>();

    private ExtentReportManager() {}

    // ── Lifecycle ──────────────────────────────────────────────────────────────

    /**
     * Initialises the {@link ExtentReports} instance and configures the Spark HTML reporter.
     *
     * <p>Must be called exactly once before any tests run, from a single-threaded
     * suite hook ({@code ISuiteListener.onStart()}).</p>
     *
     * <p>The report file is written to:
     * {@code <extent.report.dir>/<extent.report.name>_<timestamp>.html}</p>
     */
    public static void init() {
        ConfigReader config = ConfigReader.getInstance();

        String reportDir  = config.get(FrameworkConstants.KEY_EXTENT_REPORT_DIR,  FrameworkConstants.REPORTS_DIR);
        String reportName = config.get(FrameworkConstants.KEY_EXTENT_REPORT_NAME, FrameworkConstants.EXTENT_REPORT_NAME_DEFAULT);
        String reportFile = reportDir + "/" + reportName + "_" + DateUtils.timestamp() + ".html";

        try {
            Files.createDirectories(Paths.get(reportDir));
        } catch (IOException e) {
            log.warn("Could not create report directory '{}': {}", reportDir, e.getMessage());
        }

        ExtentSparkReporter spark = new ExtentSparkReporter(reportFile);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle(FrameworkConstants.EXTENT_REPORT_TITLE);
        spark.config().setReportName(FrameworkConstants.EXTENT_REPORT_TITLE);
        spark.config().setEncoding("UTF-8");
        spark.config().setTimeStampFormat(FrameworkConstants.DATETIME_FORMAT);

        extentReports = new ExtentReports();
        extentReports.attachReporter(spark);
        extentReports.setSystemInfo(FrameworkConstants.EXTENT_SYS_BROWSER,     config.getBrowser());
        extentReports.setSystemInfo(FrameworkConstants.EXTENT_SYS_ENV,         config.getEnvironment());
        extentReports.setSystemInfo(FrameworkConstants.EXTENT_SYS_OS,          System.getProperty("os.name"));
        extentReports.setSystemInfo(FrameworkConstants.EXTENT_SYS_JAVA,        System.getProperty("java.version"));
        extentReports.setSystemInfo(FrameworkConstants.EXTENT_SYS_USER,        System.getProperty("user.name"));

        log.info("Extent Report initialised: {}", reportFile);
    }

    /**
     * Creates a new {@link ExtentTest} node for the current thread.
     *
     * <p>Must be called at the start of each test method.</p>
     *
     * @param testName        the display name of the test
     * @param testDescription a short description (may be empty)
     */
    public static void createTest(String testName, String testDescription) {
        ExtentTest test = extentReports.createTest(testName, testDescription);
        extentTestHolder.set(test);
    }

    /**
     * Writes all pending test results to the HTML report file and releases resources.
     *
     * <p>Must be called exactly once after all tests complete, from a single-threaded
     * suite hook ({@code ISuiteListener.onFinish()}).</p>
     */
    public static void flush() {
        if (extentReports != null) {
            extentReports.flush();
            log.info("Extent Report flushed successfully.");
        }
    }

    // ── Logging ────────────────────────────────────────────────────────────────

    /**
     * Logs a step with the given {@link LogType} to the current thread's test node.
     *
     * @param type    the log level / status
     * @param message the step description
     */
    public static void log(LogType type, String message) {
        getTest().log(toExtentStatus(type), message);
    }

    /**
     * Logs an INFO step to the current thread's test node.
     *
     * @param message the step description
     */
    public static void info(String message) {
        getTest().info(message);
    }

    /**
     * Logs a PASS status to the current thread's test node.
     *
     * @param message the pass message
     */
    public static void pass(String message) {
        getTest().pass(message);
    }

    /**
     * Logs a FAIL status with the exception details to the current thread's test node.
     *
     * @param message   the failure message
     * @param throwable the exception that caused the failure
     */
    public static void fail(String message, Throwable throwable) {
        getTest().fail(message);
        getTest().fail(throwable);
    }

    /**
     * Logs a FAIL status to the current thread's test node.
     *
     * @param message the failure message
     */
    public static void fail(String message) {
        getTest().fail(message);
    }

    /**
     * Logs a SKIP status to the current thread's test node.
     *
     * @param message the skip reason
     */
    public static void skip(String message) {
        getTest().skip(message);
    }

    /**
     * Logs a WARNING step to the current thread's test node.
     *
     * @param message the warning message
     */
    public static void warning(String message) {
        getTest().warning(message);
    }

    /**
     * Attaches a screenshot to the current thread's test node using a file path.
     *
     * @param screenshotPath absolute path to the screenshot PNG file
     * @param title          label shown above the screenshot in the report
     */
    public static void attachScreenshot(String screenshotPath, String title) {
        if (screenshotPath == null) return;
        try {
            getTest().addScreenCaptureFromPath(screenshotPath, title);
            log.debug("Screenshot attached to Extent Report: {}", screenshotPath);
        } catch (Exception e) {
            log.warn("Failed to attach screenshot to Extent Report: {}", e.getMessage());
        }
    }

    /**
     * Attaches a screenshot inline (Base64) to the current thread's test node.
     *
     * @param base64Image Base64-encoded PNG image string
     * @param title       label shown above the screenshot
     */
    public static void attachScreenshotBase64(String base64Image, String title) {
        if (base64Image == null) return;
        try {
            getTest().fail(title,
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64Image).build());
        } catch (Exception e) {
            log.warn("Failed to attach Base64 screenshot to Extent Report: {}", e.getMessage());
        }
    }

    // ── Internal helpers ───────────────────────────────────────────────────────

    /**
     * Returns the {@link ExtentTest} bound to the current thread.
     *
     * @return the active test node
     * @throws IllegalStateException if {@link #createTest} was not called on this thread
     */
    private static ExtentTest getTest() {
        ExtentTest test = extentTestHolder.get();
        if (test == null) {
            throw new IllegalStateException(
                    "ExtentTest not initialised for thread: " + Thread.currentThread().getName() +
                    ". Ensure createTest() is called before logging.");
        }
        return test;
    }

    /**
     * Maps a {@link LogType} to the corresponding Extent {@link Status}.
     *
     * @param type the framework log type
     * @return the Extent status
     */
    private static Status toExtentStatus(LogType type) {
        return switch (type) {
            case PASS    -> Status.PASS;
            case FAIL    -> Status.FAIL;
            case SKIP    -> Status.SKIP;
            case WARNING -> Status.WARNING;
            default      -> Status.INFO;
        };
    }
}
