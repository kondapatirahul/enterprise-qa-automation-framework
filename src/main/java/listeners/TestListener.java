package listeners;

import base.DriverFactory;
import io.qameta.allure.Allure;
import io.qameta.allure.model.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import reports.ExtentReportManager;
import utilities.DateUtils;
import utilities.ScreenshotUtils;

import java.io.ByteArrayInputStream;
import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Central TestNG listener that drives the entire reporting pipeline.
 *
 * <h2>Responsibilities</h2>
 * <ul>
 *   <li>Initialise and flush {@link ExtentReportManager} at suite boundaries.</li>
 *   <li>Create an Extent test node for every test method.</li>
 *   <li>Log PASS / FAIL / SKIP to Extent Reports and Allure.</li>
 *   <li>Capture and attach screenshots on failure (and optionally on pass).</li>
 *   <li>Attach stack traces to both Extent and Allure on failure.</li>
 * </ul>
 *
 * <h2>Registration</h2>
 * <p>Registered in {@code testng.xml} — no per-test annotation required:</p>
 * <pre>{@code
 * <listeners>
 *   <listener class-name="listeners.TestListener"/>
 * </listeners>
 * }</pre>
 */
public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    // ── ISuiteListener ─────────────────────────────────────────────────────────

    /**
     * Initialises the Extent Report before any test in the suite runs.
     *
     * <p>Called once on the suite thread — safe to initialise the shared
     * {@link ExtentReportManager} here without synchronisation.</p>
     *
     * @param suite the TestNG suite about to start
     */
    @Override
    public void onStart(ISuite suite) {
        log.info("═══════════════════════════════════════════════════════");
        log.info("  Suite Starting: {}", suite.getName());
        log.info("  Started At:     {}", DateUtils.currentDateTime());
        log.info("═══════════════════════════════════════════════════════");
        ExtentReportManager.init();
    }

    /**
     * Flushes the Extent Report after all tests in the suite have completed.
     *
     * @param suite the completed TestNG suite
     */
    @Override
    public void onFinish(ISuite suite) {
        log.info("═══════════════════════════════════════════════════════");
        log.info("  Suite Finished: {}", suite.getName());
        log.info("  Finished At:    {}", DateUtils.currentDateTime());
        log.info("═══════════════════════════════════════════════════════");
        ExtentReportManager.flush();
    }

    // ── ITestListener ──────────────────────────────────────────────────────────

    /**
     * Creates an Extent test node and logs the test start.
     *
     * @param result the TestNG result for the starting test
     */
    @Override
    public void onTestStart(ITestResult result) {
        String testName   = getTestName(result);
        String methodDesc = getDescription(result);

        log.info("▶ TEST START  │ {}", testName);
        ExtentReportManager.createTest(testName, methodDesc);
        ExtentReportManager.info("Test started at: " + DateUtils.currentDateTime());
        ExtentReportManager.info("Browser: " + config().getBrowser()
                + " | Environment: " + config().getEnvironment());
    }

    /**
     * Logs a PASS result to Extent and Allure.
     * Optionally captures a screenshot if {@code screenshot.on.pass=true}.
     *
     * @param result the TestNG result for the passed test
     */
    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = getTestName(result);
        log.info("✔ TEST PASSED │ {} ({}ms)", testName, getDuration(result));

        ExtentReportManager.pass("Test PASSED in " + getDuration(result) + "ms");
        Allure.getLifecycle().updateTestCase(tc -> tc.setStatus(Status.PASSED));

        if (config().isScreenshotOnPass()) {
            attachScreenshotToReports(result, "PASS");
        }
    }

    /**
     * Logs a FAIL result to Extent and Allure, captures a screenshot,
     * and attaches the full stack trace.
     *
     * @param result the TestNG result for the failed test
     */
    @Override
    public void onTestFailure(ITestResult result) {
        String testName = getTestName(result);
        Throwable cause = result.getThrowable();

        log.error("✘ TEST FAILED │ {} ({}ms)", testName, getDuration(result));
        if (cause != null) {
            log.error("  Cause: {}", cause.getMessage());
        }

        ExtentReportManager.fail("Test FAILED in " + getDuration(result) + "ms",
                cause != null ? cause : new RuntimeException("Unknown failure"));
        ExtentReportManager.fail("<pre>" + stackTraceToString(cause) + "</pre>");

        attachScreenshotToReports(result, "FAILURE");

        Allure.getLifecycle().updateTestCase(tc -> tc.setStatus(Status.FAILED));
        if (cause != null) {
            Allure.addAttachment("Failure Stack Trace", "text/plain", stackTraceToString(cause));
        }
    }

    /**
     * Logs a SKIP result to Extent and Allure.
     *
     * @param result the TestNG result for the skipped test
     */
    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = getTestName(result);
        Throwable cause = result.getThrowable();
        String reason   = (cause != null) ? cause.getMessage() : "No reason provided";

        log.warn("⊘ TEST SKIPPED │ {} — {}", testName, reason);

        ExtentReportManager.skip("Test SKIPPED — " + reason);
        Allure.getLifecycle().updateTestCase(tc -> tc.setStatus(Status.SKIPPED));
    }

    /** Not used — retained for interface completeness. */
    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) { /* not used */ }

    /** Not used — retained for interface completeness. */
    @Override
    public void onStart(ITestContext context) { /* not used */ }

    /** Not used — retained for interface completeness. */
    @Override
    public void onFinish(ITestContext context) { /* not used */ }

    // ── Screenshot helpers ─────────────────────────────────────────────────────

    /**
     * Captures a screenshot and attaches it to both Extent Reports and Allure.
     *
     * <p>Safely handles the case where the driver is not available (e.g. driver
     * init itself failed) by catching and logging the error instead of throwing.</p>
     *
     * @param result    the TestNG result providing the test name
     * @param qualifier {@code "FAILURE"} or {@code "PASS"}
     */
    private void attachScreenshotToReports(ITestResult result, String qualifier) {
        try {
            WebDriver driver = DriverFactory.getDriver();

            // ── Extent: file-based attachment ──────────────────────────────────
            String path = "FAILURE".equals(qualifier)
                    ? ScreenshotUtils.captureOnFailure(driver, getTestName(result))
                    : ScreenshotUtils.captureOnPass(driver, getTestName(result));

            if (path != null) {
                ExtentReportManager.attachScreenshot(path, qualifier + " Screenshot");
            }

            // ── Allure: byte-array attachment ──────────────────────────────────
            byte[] screenshotBytes = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(
                    qualifier + " Screenshot — " + getTestName(result),
                    "image/png",
                    new ByteArrayInputStream(screenshotBytes),
                    ".png");

        } catch (Exception e) {
            log.warn("Could not capture screenshot for '{}': {}", getTestName(result), e.getMessage());
        }
    }

    // ── Internal helpers ───────────────────────────────────────────────────────

    /**
     * Builds a human-readable test name from the class and method name.
     *
     * @param result the TestNG result
     * @return formatted test name, e.g. {@code "LoginTest.validLoginTest"}
     */
    private String getTestName(ITestResult result) {
        return result.getTestClass().getRealClass().getSimpleName()
                + "." + result.getMethod().getMethodName();
    }

    /**
     * Returns the {@code description} attribute of the {@code @Test} annotation,
     * or an empty string if none is set.
     *
     * @param result the TestNG result
     * @return test description string
     */
    private String getDescription(ITestResult result) {
        String desc = result.getMethod().getDescription();
        return (desc != null) ? desc : "";
    }

    /**
     * Returns the test execution duration in milliseconds.
     *
     * @param result the TestNG result
     * @return duration in ms
     */
    private long getDuration(ITestResult result) {
        return result.getEndMillis() - result.getStartMillis();
    }

    /**
     * Converts a {@link Throwable} stack trace to a plain string.
     *
     * @param t the throwable; may be {@code null}
     * @return stack trace string, or {@code "No exception"} if {@code t} is null
     */
    private String stackTraceToString(Throwable t) {
        if (t == null) return "No exception";
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    /** Convenience accessor for {@link config.ConfigReader}. */
    private config.ConfigReader config() {
        return config.ConfigReader.getInstance();
    }
}
