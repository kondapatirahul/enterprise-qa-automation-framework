package utilities;

import constants.FrameworkConstants;
import exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Screenshot capture utility for the automation framework.
 *
 * <p>Supports on-demand capture and failure-triggered capture.
 * All screenshots are saved to the configured directory with a
 * timestamp-based file name to prevent collisions during parallel runs.</p>
 *
 * <p>The output directory is created automatically if it does not exist.</p>
 *
 * <p>This class must never be instantiated.</p>
 */
public final class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);

    private ScreenshotUtils() {}

    // ── Public API ─────────────────────────────────────────────────────────────

    /**
     * Captures a screenshot on demand and saves it to the configured screenshot directory.
     *
     * <p>File name format: {@code <testName>_<timestamp>.png}</p>
     *
     * @param driver   the active {@link WebDriver}; must implement {@link TakesScreenshot}
     * @param testName logical name for the test or action (used in the file name)
     * @return the absolute path of the saved screenshot file
     * @throws FrameworkException if the driver does not support screenshots or the
     *                            file cannot be written
     */
    public static String capture(WebDriver driver, String testName) {
        return saveScreenshot(driver, testName, "CAPTURE");
    }

    /**
     * Captures a screenshot on test failure.
     *
     * <p>Intended to be called from a TestNG listener or {@code @AfterMethod}.
     * Only captures if {@code screenshot.on.failure=true} in config.</p>
     *
     * @param driver   the active {@link WebDriver}
     * @param testName the name of the failed test (used in the file name)
     * @return the absolute path of the saved screenshot, or {@code null} if
     *         screenshot-on-failure is disabled in config
     */
    public static String captureOnFailure(WebDriver driver, String testName) {
        if (!config().isScreenshotOnFailure()) {
            log.debug("Screenshot on failure is disabled — skipping capture for: {}", testName);
            return null;
        }
        return saveScreenshot(driver, testName, "FAILURE");
    }

    /**
     * Captures a screenshot on test pass.
     *
     * <p>Only captures if {@code screenshot.on.pass=true} in config.</p>
     *
     * @param driver   the active {@link WebDriver}
     * @param testName the name of the passed test (used in the file name)
     * @return the absolute path of the saved screenshot, or {@code null} if
     *         screenshot-on-pass is disabled in config
     */
    public static String captureOnPass(WebDriver driver, String testName) {
        if (!config().isScreenshotOnPass()) {
            log.debug("Screenshot on pass is disabled — skipping capture for: {}", testName);
            return null;
        }
        return saveScreenshot(driver, testName, "PASS");
    }

    // ── Core implementation ────────────────────────────────────────────────────

    /**
     * Performs the actual screenshot capture and file write.
     *
     * @param driver    the active {@link WebDriver}
     * @param testName  logical test name for the file name
     * @param qualifier a short label (e.g. {@code "FAILURE"}, {@code "CAPTURE"})
     *                  inserted between the test name and timestamp
     * @return absolute path of the saved file
     */
    private static String saveScreenshot(WebDriver driver, String testName, String qualifier) {
        if (!(driver instanceof TakesScreenshot)) {
            throw new FrameworkException(
                    "WebDriver does not support screenshots: " + driver.getClass().getName());
        }

        Path screenshotDir = resolveScreenshotDir();
        String fileName = buildFileName(testName, qualifier);
        Path destination = screenshotDir.resolve(fileName);

        try {
            Path tempFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
            Files.copy(tempFile, destination, StandardCopyOption.REPLACE_EXISTING);
            String absolutePath = destination.toAbsolutePath().toString();
            log.info("Screenshot saved [{}]: {}", qualifier, absolutePath);
            return absolutePath;
        } catch (IOException e) {
            throw new FrameworkException(
                    "Failed to save screenshot to: " + destination, e);
        }
    }

    /**
     * Resolves and creates the screenshot output directory if it does not exist.
     *
     * @return the {@link Path} to the screenshot directory
     */
    private static Path resolveScreenshotDir() {
        String dirName = config().get(
                FrameworkConstants.KEY_SCREENSHOT_DIR, FrameworkConstants.SCREENSHOT_DIR);
        Path dir = Paths.get(dirName);
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new FrameworkException(
                    "Failed to create screenshot directory: " + dir.toAbsolutePath(), e);
        }
        return dir;
    }

    /**
     * Builds a safe, unique file name for a screenshot.
     *
     * <p>Format: {@code <sanitisedTestName>_<qualifier>_<timestamp>.png}</p>
     *
     * @param testName  raw test name (may contain spaces or special chars)
     * @param qualifier short label for the capture context
     * @return a file-system-safe PNG file name
     */
    private static String buildFileName(String testName, String qualifier) {
        String safeName = testName.replaceAll("[^a-zA-Z0-9_\\-]", "_");
        return safeName + "_" + qualifier + "_" + DateUtils.timestamp() + ".png";
    }

    /** Convenience accessor to avoid repeating {@code ConfigReader.getInstance()}. */
    private static config.ConfigReader config() {
        return config.ConfigReader.getInstance();
    }
}
