package base;

import config.ConfigReader;
import constants.FrameworkConstants;
import enums.BrowserType;
import exceptions.FrameworkException;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;

import java.time.Duration;

/**
 * Thread-safe WebDriver factory for the automation framework.
 *
 * <p>Manages one {@link WebDriver} instance per thread via {@link ThreadLocal},
 * enabling safe parallel test execution without shared state.</p>
 *
 * <h2>Responsibilities</h2>
 * <ul>
 *   <li>Resolve the target browser from {@link ConfigReader} (overridable via {@code -Dbrowser=}).</li>
 *   <li>Configure headless, incognito/private, and window-maximise modes.</li>
 *   <li>Set implicit wait and page load timeouts.</li>
 *   <li>Provide {@link #getDriver()} and {@link #quitDriver()} as the only public API.</li>
 * </ul>
 *
 * <p>This class must never be instantiated — all methods are static.</p>
 */
public final class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    /** Holds one WebDriver per thread; never shared across threads. */
    private static final ThreadLocal<WebDriver> driverHolder = new ThreadLocal<>();

    private DriverFactory() {}

    // ── Public API ─────────────────────────────────────────────────────────────

    /**
     * Initialises a new {@link WebDriver} for the current thread.
     *
     * <p>The browser type is resolved from {@link ConfigReader#getBrowser()},
     * which itself honours the {@code -Dbrowser} system property override.</p>
     *
     * @throws FrameworkException if the browser type is unsupported or driver
     *                            initialisation fails
     */
    public static void initDriver() {
        ConfigReader config = ConfigReader.getInstance();
        BrowserType browser = BrowserType.fromString(config.getBrowser());
        log.info("Initialising {} driver [headless={}, environment={}]",
                browser, config.isHeadless(), config.getEnvironment());

        WebDriver driver = null;
        try {
            driver = createDriver(browser, config);
            applyTimeouts(driver, config);

            if (config.isMaximize() && !config.isHeadless()) {
                driver.manage().window().maximize();
                log.debug("Browser window maximised");
            }

            driverHolder.set(driver);
            log.info("{} driver initialised successfully", browser);

        } catch (Exception e) {
            // Quit the driver if it was created but setup failed, then clean the ThreadLocal.
            if (driver != null) {
                try { driver.quit(); } catch (Exception qe) { log.warn("Failed to quit driver during error cleanup: {}", qe.getMessage()); }
            }
            driverHolder.remove();
            if (e instanceof FrameworkException fe) throw fe;
            throw new FrameworkException(
                    "Failed to initialise " + browser + " driver: " + e.getMessage(), e);
        }
    }

    /**
     * Returns the {@link WebDriver} bound to the current thread.
     *
     * @return the active {@link WebDriver} instance
     * @throws FrameworkException if {@link #initDriver()} has not been called on this thread
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverHolder.get();
        if (driver == null) {
            throw new FrameworkException(
                    "WebDriver is not initialised for thread: " + Thread.currentThread().getName() +
                    ". Call DriverFactory.initDriver() before getDriver().");
        }
        return driver;
    }

    /**
     * Quits the {@link WebDriver} bound to the current thread and removes it
     * from the {@link ThreadLocal} to prevent memory leaks.
     *
     * <p>Safe to call even if no driver is initialised — it will log a warning
     * and return without throwing.</p>
     */
    public static void quitDriver() {
        WebDriver driver = driverHolder.get();
        if (driver == null) {
            log.warn("quitDriver() called but no driver found for thread: {}",
                    Thread.currentThread().getName());
            return;
        }
        try {
            driver.quit();
            log.info("WebDriver quit successfully for thread: {}", Thread.currentThread().getName());
        } catch (Exception e) {
            log.error("Error while quitting WebDriver: {}", e.getMessage(), e);
        } finally {
            driverHolder.remove();
        }
    }

    // ── Browser creation ───────────────────────────────────────────────────────

    /**
     * Delegates to the appropriate browser-specific builder based on {@code browser}.
     */
    private static WebDriver createDriver(BrowserType browser, ConfigReader config) {
        return switch (browser) {
            case CHROME  -> createChromeDriver(config);
            case FIREFOX -> createFirefoxDriver(config);
            case EDGE    -> createEdgeDriver(config);
        };
    }

    /**
     * Builds and returns a {@link ChromeDriver} with the resolved options.
     */
    private static WebDriver createChromeDriver(ConfigReader config) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        applyCommonChromiumArgs(options, config);
        if (config.isHeadless()) {
            options.addArguments("--headless=new");
            options.addArguments(FrameworkConstants.ARG_WINDOW_SIZE);
            log.debug("Chrome headless mode enabled");
        }
        if (isIncognito(config)) {
            options.addArguments(FrameworkConstants.ARG_INCOGNITO_CHROME);
            log.debug("Chrome incognito mode enabled");
        }
        return new ChromeDriver(options);
    }

    /**
     * Builds and returns a {@link FirefoxDriver} with the resolved options.
     */
    private static WebDriver createFirefoxDriver(ConfigReader config) {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        if (config.isHeadless()) {
            options.addArguments(FrameworkConstants.ARG_HEADLESS_FIREFOX);
            log.debug("Firefox headless mode enabled");
        }
        if (isIncognito(config)) {
            FirefoxProfile profile = new FirefoxProfile();
            profile.setPreference("browser.privatebrowsing.autostart", true);
            options.setProfile(profile);
            log.debug("Firefox private browsing enabled");
        }
        options.addPreference(FrameworkConstants.FF_PREF_SIGNON_AUTOFILL, false);
        return new FirefoxDriver(options);
    }

    /**
     * Builds and returns an {@link EdgeDriver} with the resolved options.
     */
    private static WebDriver createEdgeDriver(ConfigReader config) {
        WebDriverManager.edgedriver().setup();
        EdgeOptions options = new EdgeOptions();
        applyCommonChromiumArgs(options, config);
        if (config.isHeadless()) {
            options.addArguments("--headless=new");
            options.addArguments(FrameworkConstants.ARG_WINDOW_SIZE);
            log.debug("Edge headless mode enabled");
        }
        if (isIncognito(config)) {
            options.addArguments(FrameworkConstants.ARG_INPRIVATE_EDGE);
            log.debug("Edge InPrivate mode enabled");
        }
        return new EdgeDriver(options);
    }

    // ── Shared helpers ─────────────────────────────────────────────────────────

    /**
     * Applies Chromium-based arguments shared by both Chrome and Edge.
     *
     * <p>Centralises common args to avoid duplication between
     * {@link #createChromeDriver} and {@link #createEdgeDriver}.</p>
     *
     * @param options the Chromium options instance (Chrome or Edge)
     * @param config  the active configuration reader
     */
    private static void applyCommonChromiumArgs(
            org.openqa.selenium.chromium.ChromiumOptions<?> options, ConfigReader config) {
        options.addArguments(FrameworkConstants.ARG_DISABLE_INFOBARS);
        options.addArguments(FrameworkConstants.ARG_DISABLE_EXTENSIONS);
        options.addArguments(FrameworkConstants.ARG_DISABLE_GPU);
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
    }

    /**
     * Applies implicit wait and page load timeout to the given driver.
     *
     * @param driver the active {@link WebDriver}
     * @param config the active configuration reader
     */
    private static void applyTimeouts(WebDriver driver, ConfigReader config) {
        driver.manage().timeouts()
              .implicitlyWait(Duration.ofSeconds(config.getImplicitWait()))
              .pageLoadTimeout(Duration.ofSeconds(config.getPageLoadTimeout()));
        log.debug("Timeouts set — implicit: {}s, pageLoad: {}s",
                config.getImplicitWait(), config.getPageLoadTimeout());
    }

    /**
     * Resolves whether incognito/private mode should be enabled.
     *
     * <p>Reads the {@code incognito} system property or config key.
     * Defaults to {@code false} if absent.</p>
     *
     * @param config the active configuration reader
     * @return {@code true} if incognito mode is requested
     */
    private static boolean isIncognito(ConfigReader config) {
        return config.getBoolean("incognito", false);
    }
}
