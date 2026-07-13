package utilities;

import config.ConfigReader;
import exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Explicit wait utility for the automation framework.
 *
 * <p>All waits are backed by {@link WebDriverWait} and {@link ExpectedConditions}.
 * {@code Thread.sleep()} is never used.</p>
 *
 * <p>The default timeout is read from {@link ConfigReader#getExplicitWait()}.
 * Every method also has an overload accepting a custom timeout in seconds,
 * allowing per-call tuning without changing global config.</p>
 *
 * <p>Ignored exceptions ({@link NoSuchElementException},
 * {@link StaleElementReferenceException}) are configured on every
 * {@link WebDriverWait} instance so transient DOM mutations do not cause
 * spurious failures.</p>
 *
 * <p>This class must never be instantiated.</p>
 */
public final class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);

    private WaitUtils() {}

    // ── WebDriverWait factory ──────────────────────────────────────────────────

    /**
     * Creates a {@link FluentWait} with the configured default explicit wait timeout.
     *
     * <p>In Selenium 4, {@link WebDriverWait#ignoring} returns {@link FluentWait},
     * so the factory returns the common supertype to avoid a cast error.</p>
     *
     * @param driver the active {@link WebDriver}
     * @return a configured {@link FluentWait}
     */
    private static FluentWait<WebDriver> wait(WebDriver driver) {
        return wait(driver, ConfigReader.getInstance().getExplicitWait());
    }

    /**
     * Creates a {@link FluentWait} with a custom timeout.
     *
     * @param driver         the active {@link WebDriver}
     * @param timeoutSeconds wait duration in seconds
     * @return a configured {@link FluentWait}
     */
    private static FluentWait<WebDriver> wait(WebDriver driver, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
    }

    // ── Visibility ─────────────────────────────────────────────────────────────

    /**
     * Waits until the element located by {@code locator} is visible in the DOM.
     *
     * @param driver  the active {@link WebDriver}
     * @param locator the {@link By} locator strategy
     * @return the visible {@link WebElement}
     * @throws FrameworkException if the element is not visible within the timeout
     */
    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        return waitForVisibility(driver, locator, ConfigReader.getInstance().getExplicitWait());
    }

    /**
     * Waits until the element located by {@code locator} is visible, with a custom timeout.
     *
     * @param driver         the active {@link WebDriver}
     * @param locator        the {@link By} locator strategy
     * @param timeoutSeconds custom wait duration in seconds
     * @return the visible {@link WebElement}
     * @throws FrameworkException if the element is not visible within the timeout
     */
    public static WebElement waitForVisibility(WebDriver driver, By locator, int timeoutSeconds) {
        log.debug("Waiting for visibility of element: {} ({}s)", locator, timeoutSeconds);
        try {
            return wait(driver, timeoutSeconds)
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (Exception e) {
            throw new FrameworkException(
                    "Element not visible after " + timeoutSeconds + "s: " + locator, e);
        }
    }

    /**
     * Waits until the given {@link WebElement} is visible.
     *
     * @param driver  the active {@link WebDriver}
     * @param element the target element
     * @return the visible {@link WebElement}
     * @throws FrameworkException if the element is not visible within the timeout
     */
    public static WebElement waitForVisibility(WebDriver driver, WebElement element) {
        log.debug("Waiting for visibility of element: {}", element);
        try {
            return wait(driver).until(ExpectedConditions.visibilityOf(element));
        } catch (Exception e) {
            throw new FrameworkException("Element not visible within timeout: " + element, e);
        }
    }

    // ── Clickability ───────────────────────────────────────────────────────────

    /**
     * Waits until the element located by {@code locator} is clickable
     * (visible and enabled).
     *
     * @param driver  the active {@link WebDriver}
     * @param locator the {@link By} locator strategy
     * @return the clickable {@link WebElement}
     * @throws FrameworkException if the element is not clickable within the timeout
     */
    public static WebElement waitForClickability(WebDriver driver, By locator) {
        return waitForClickability(driver, locator, ConfigReader.getInstance().getExplicitWait());
    }

    /**
     * Waits until the element located by {@code locator} is clickable, with a custom timeout.
     *
     * @param driver         the active {@link WebDriver}
     * @param locator        the {@link By} locator strategy
     * @param timeoutSeconds custom wait duration in seconds
     * @return the clickable {@link WebElement}
     * @throws FrameworkException if the element is not clickable within the timeout
     */
    public static WebElement waitForClickability(WebDriver driver, By locator, int timeoutSeconds) {
        log.debug("Waiting for clickability of element: {} ({}s)", locator, timeoutSeconds);
        try {
            return wait(driver, timeoutSeconds)
                    .until(ExpectedConditions.elementToBeClickable(locator));
        } catch (Exception e) {
            throw new FrameworkException(
                    "Element not clickable after " + timeoutSeconds + "s: " + locator, e);
        }
    }

    /**
     * Waits until the given {@link WebElement} is clickable.
     *
     * @param driver  the active {@link WebDriver}
     * @param element the target element
     * @return the clickable {@link WebElement}
     * @throws FrameworkException if the element is not clickable within the timeout
     */
    public static WebElement waitForClickability(WebDriver driver, WebElement element) {
        log.debug("Waiting for clickability of element: {}", element);
        try {
            return wait(driver).until(ExpectedConditions.elementToBeClickable(element));
        } catch (Exception e) {
            throw new FrameworkException("Element not clickable within timeout: " + element, e);
        }
    }

    // ── Presence ───────────────────────────────────────────────────────────────

    /**
     * Waits until an element matching {@code locator} is present in the DOM.
     *
     * <p>The element does not need to be visible — only present in the page source.</p>
     *
     * @param driver  the active {@link WebDriver}
     * @param locator the {@link By} locator strategy
     * @return the present {@link WebElement}
     * @throws FrameworkException if no element is present within the timeout
     */
    public static WebElement waitForPresence(WebDriver driver, By locator) {
        return waitForPresence(driver, locator, ConfigReader.getInstance().getExplicitWait());
    }

    /**
     * Waits until an element matching {@code locator} is present in the DOM,
     * with a custom timeout.
     *
     * @param driver         the active {@link WebDriver}
     * @param locator        the {@link By} locator strategy
     * @param timeoutSeconds custom wait duration in seconds
     * @return the present {@link WebElement}
     * @throws FrameworkException if no element is present within the timeout
     */
    public static WebElement waitForPresence(WebDriver driver, By locator, int timeoutSeconds) {
        log.debug("Waiting for presence of element: {} ({}s)", locator, timeoutSeconds);
        try {
            return wait(driver, timeoutSeconds)
                    .until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (Exception e) {
            throw new FrameworkException(
                    "Element not present in DOM after " + timeoutSeconds + "s: " + locator, e);
        }
    }

    /**
     * Waits until all elements matching {@code locator} are present in the DOM.
     *
     * @param driver  the active {@link WebDriver}
     * @param locator the {@link By} locator strategy
     * @return list of present {@link WebElement}s
     * @throws FrameworkException if no elements are present within the timeout
     */
    public static List<WebElement> waitForPresenceOfAll(WebDriver driver, By locator) {
        log.debug("Waiting for presence of all elements: {}", locator);
        try {
            return wait(driver)
                    .until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
        } catch (Exception e) {
            throw new FrameworkException(
                    "Elements not present in DOM within timeout: " + locator, e);
        }
    }

    /**
     * Waits until all elements matching {@code locator} are present in the DOM,
     * with a custom timeout.
     *
     * @param driver         the active {@link WebDriver}
     * @param locator        the {@link By} locator strategy
     * @param timeoutSeconds custom wait duration in seconds
     * @return list of present {@link WebElement}s
     * @throws FrameworkException if no elements are present within the timeout
     */
    public static List<WebElement> waitForPresenceOfAll(WebDriver driver, By locator, int timeoutSeconds) {
        log.debug("Waiting for presence of all elements: {} ({}s)", locator, timeoutSeconds);
        try {
            return wait(driver, timeoutSeconds)
                    .until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
        } catch (Exception e) {
            throw new FrameworkException(
                    "Elements not present in DOM after " + timeoutSeconds + "s: " + locator, e);
        }
    }

    // ── URL / Title ────────────────────────────────────────────────────────────

    /**
     * Waits until the current page URL contains the given fragment.
     *
     * @param driver      the active {@link WebDriver}
     * @param urlFragment the substring expected in the URL
     * @throws FrameworkException if the URL does not contain the fragment within the timeout
     */
    public static void waitForUrlContains(WebDriver driver, String urlFragment) {
        log.debug("Waiting for URL to contain: '{}'", urlFragment);
        try {
            wait(driver).until(ExpectedConditions.urlContains(urlFragment));
        } catch (Exception e) {
            throw new FrameworkException(
                    "URL did not contain '" + urlFragment + "' within timeout", e);
        }
    }

    /**
     * Waits until the page title contains the given text.
     *
     * @param driver        the active {@link WebDriver}
     * @param titleFragment the substring expected in the page title
     * @throws FrameworkException if the title does not contain the fragment within the timeout
     */
    public static void waitForTitleContains(WebDriver driver, String titleFragment) {
        log.debug("Waiting for title to contain: '{}'", titleFragment);
        try {
            wait(driver).until(ExpectedConditions.titleContains(titleFragment));
        } catch (Exception e) {
            throw new FrameworkException(
                    "Page title did not contain '" + titleFragment + "' within timeout", e);
        }
    }

    // ── Generic ────────────────────────────────────────────────────────────────

    /**
     * Waits for any custom {@link ExpectedCondition} with the default timeout.
     *
     * <p>Use this for conditions not covered by the named methods above.</p>
     *
     * @param driver    the active {@link WebDriver}
     * @param condition the condition to wait for
     * @param <T>       the return type of the condition
     * @return the condition's result
     * @throws FrameworkException if the condition is not met within the timeout
     */
    public static <T> T waitFor(WebDriver driver, ExpectedCondition<T> condition) {
        log.debug("Waiting for custom condition: {}", condition);
        try {
            return wait(driver).until(condition);
        } catch (Exception e) {
            throw new FrameworkException(
                    "Custom condition not met within timeout: " + condition, e);
        }
    }
}
