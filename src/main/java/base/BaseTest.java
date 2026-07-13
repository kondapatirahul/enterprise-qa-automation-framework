package base;

import config.ConfigReader;
import enums.LogType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import reports.ExtentReportManager;

import java.lang.reflect.Method;

/**
 * Abstract base class for all TestNG test classes.
 *
 * <h2>Responsibilities</h2>
 * <ul>
 *   <li>Manages the WebDriver lifecycle per test method via {@link DriverFactory}.</li>
 *   <li>Navigates to the configured application URL before each test.</li>
 *   <li>Provides {@link #logStep(String)} for dual Log4j2 + Extent step logging.</li>
 *   <li>Provides {@link #getDriver()} and {@link #getConfig()} accessors for subclasses.</li>
 * </ul>
 *
 * <p>Pass/fail/skip reporting is handled entirely by {@link listeners.TestListener}
 * — {@code BaseTest} does not duplicate that logic.</p>
 *
 * <h2>Usage</h2>
 * <pre>{@code
 * public class LoginTest extends BaseTest {
 *
 *     @Test(description = "Valid admin login navigates to dashboard")
 *     public void validLoginTest() {
 *         logStep("Enter username");
 *         // page interactions...
 *         logStep("Assert dashboard is visible");
 *         // assertions...
 *     }
 * }
 * }</pre>
 *
 * <p>Subclasses must not override {@code setUp} or {@code tearDown} without
 * calling {@code super} — doing so will break driver lifecycle management.</p>
 */
public abstract class BaseTest {

    private static final Logger log = LogManager.getLogger(BaseTest.class);

    // ── TestNG lifecycle ───────────────────────────────────────────────────────

    /**
     * Initialises the WebDriver and navigates to the application URL before each test.
     *
     * @param method the TestNG test method about to execute (injected by TestNG)
     */
    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        log.debug("setUp() — initialising driver for: {}.{}",
                getClass().getSimpleName(), method.getName());
        DriverFactory.initDriver();
        String url = ConfigReader.getInstance().getAppUrl();
        getDriver().get(url);
        log.debug("Navigated to base URL: {}", url);
    }

    /**
     * Quits the WebDriver after each test method, regardless of outcome.
     *
     * <p>Status logging is intentionally omitted here — {@link listeners.TestListener}
     * owns all pass/fail/skip reporting to keep concerns separated.</p>
     *
     * @param result the TestNG result for the completed test (injected by TestNG)
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        log.debug("tearDown() — quitting driver for: {}.{}",
                result.getTestClass().getRealClass().getSimpleName(),
                result.getMethod().getMethodName());
        DriverFactory.quitDriver();
    }

    // ── Protected API for subclasses ───────────────────────────────────────────

    /**
     * Logs a test step to both Log4j2 and the active Extent Report node.
     *
     * <p>Use this in test methods to record meaningful steps that appear
     * in both the console/log file and the HTML report.</p>
     *
     * <pre>{@code
     * logStep("Click the Login button");
     * logStep("Verify error message is displayed");
     * }</pre>
     *
     * @param stepDescription a human-readable description of the step
     */
    protected void logStep(String stepDescription) {
        log.info("  ↳ STEP: {}", stepDescription);
        ExtentReportManager.log(LogType.INFO, stepDescription);
    }

    /**
     * Returns the {@link WebDriver} bound to the current thread.
     *
     * @return the active {@link WebDriver} for this thread
     */
    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    /**
     * Returns the singleton {@link ConfigReader}.
     *
     * @return the shared configuration reader
     */
    protected ConfigReader getConfig() {
        return ConfigReader.getInstance();
    }
}
