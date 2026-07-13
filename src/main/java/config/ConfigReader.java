package config;

import constants.FrameworkConstants;
import exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton configuration reader for the automation framework.
 *
 * <p>Loads {@code config.properties} from the classpath once on first access.
 * Any property can be overridden at runtime via a JVM system property
 * (e.g. {@code -Dbrowser=firefox}), enabling CI/CD parameterisation without
 * modifying the properties file.</p>
 *
 * <p>Resolution order (highest to lowest priority):</p>
 * <ol>
 *   <li>JVM system property ({@code -Dkey=value})</li>
 *   <li>Value in {@code config.properties}</li>
 *   <li>Hardcoded default in {@link FrameworkConstants}</li>
 * </ol>
 *
 * <p>Thread-safe via the initialisation-on-demand holder idiom — no synchronisation
 * overhead on every read.</p>
 */
public final class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);

    private final Properties properties;

    // ── Initialisation-on-demand holder (lazy, thread-safe, no locks) ──────────

    private ConfigReader() {
        properties = new Properties();
        try (InputStream stream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(FrameworkConstants.CONFIG_FILE_PATH)) {

            if (stream == null) {
                throw new FrameworkException(
                        "Configuration file not found on classpath: " +
                        FrameworkConstants.CONFIG_FILE_PATH);
            }
            properties.load(stream);
            log.debug("Loaded configuration from '{}'", FrameworkConstants.CONFIG_FILE_PATH);

        } catch (IOException e) {
            throw new FrameworkException(
                    "Failed to load configuration file: " + FrameworkConstants.CONFIG_FILE_PATH, e);
        }
    }

    private static final class Holder {
        private static final ConfigReader INSTANCE = new ConfigReader();
    }

    /**
     * Returns the singleton {@link ConfigReader} instance.
     *
     * @return the single shared instance
     */
    public static ConfigReader getInstance() {
        return Holder.INSTANCE;
    }

    // ── Public accessors ───────────────────────────────────────────────────────

    /**
     * Retrieves a property value by key, with system property override support.
     *
     * @param key the property key
     * @return the resolved value, or {@code null} if absent in both sources
     */
    public String get(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            log.debug("Property '{}' overridden by system property: '{}'", key, systemValue);
            return systemValue.trim();
        }
        String fileValue = properties.getProperty(key);
        return fileValue != null ? fileValue.trim() : null;
    }

    /**
     * Retrieves a property value, returning {@code defaultValue} if absent.
     *
     * @param key          the property key
     * @param defaultValue fallback value when the key is not found
     * @return the resolved value or {@code defaultValue}
     */
    public String get(String key, String defaultValue) {
        String value = get(key);
        return (value != null) ? value : defaultValue;
    }

    /**
     * Retrieves a property as an {@code int}, returning {@code defaultValue} if absent or unparseable.
     *
     * @param key          the property key
     * @param defaultValue fallback integer value
     * @return the resolved integer value or {@code defaultValue}
     */
    public int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            log.warn("Property '{}' value '{}' is not a valid integer. Using default: {}", key, value, defaultValue);
            return defaultValue;
        }
    }

    /**
     * Retrieves a property as a {@code boolean}.
     *
     * <p>Returns {@code true} only when the resolved value equals {@code "true"}
     * (case-insensitive). Returns {@code defaultValue} when the key is absent.</p>
     *
     * @param key          the property key
     * @param defaultValue fallback boolean value
     * @return the resolved boolean value or {@code defaultValue}
     */
    public boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        return (value != null) ? Boolean.parseBoolean(value) : defaultValue;
    }

    // ── Convenience methods ────────────────────────────────────────────────────

    /**
     * Returns the configured browser name (lower-cased).
     * Defaults to {@link FrameworkConstants#DEFAULT_BROWSER} if absent.
     *
     * @return browser name string
     */
    public String getBrowser() {
        return get(FrameworkConstants.KEY_BROWSER, FrameworkConstants.DEFAULT_BROWSER).toLowerCase();
    }

    /**
     * Returns whether headless mode is enabled.
     *
     * @return {@code true} if headless mode is active
     */
    public boolean isHeadless() {
        return getBoolean(FrameworkConstants.KEY_HEADLESS, false);
    }

    /**
     * Returns whether the browser window should be maximised on launch.
     *
     * @return {@code true} if window maximise is enabled
     */
    public boolean isMaximize() {
        return getBoolean(FrameworkConstants.KEY_MAXIMIZE, true);
    }

    /**
     * Returns the application base URL.
     *
     * @return the configured URL string
     * @throws FrameworkException if the URL property is missing
     */
    public String getAppUrl() {
        String url = get(FrameworkConstants.KEY_APP_URL);
        if (url == null || url.isBlank()) {
            throw new FrameworkException("Required property '" + FrameworkConstants.KEY_APP_URL + "' is not configured.");
        }
        return url;
    }

    /**
     * Returns the target environment name.
     * Defaults to {@link FrameworkConstants#DEFAULT_ENVIRONMENT} if absent.
     *
     * @return environment name string
     */
    public String getEnvironment() {
        return get(FrameworkConstants.KEY_ENVIRONMENT, FrameworkConstants.DEFAULT_ENVIRONMENT);
    }

    /**
     * Returns the implicit wait duration in seconds.
     *
     * @return implicit wait seconds
     */
    public int getImplicitWait() {
        return getInt(FrameworkConstants.KEY_IMPLICIT_WAIT, FrameworkConstants.DEFAULT_IMPLICIT_WAIT);
    }

    /**
     * Returns the explicit wait duration in seconds.
     *
     * @return explicit wait seconds
     */
    public int getExplicitWait() {
        return getInt(FrameworkConstants.KEY_EXPLICIT_WAIT, FrameworkConstants.DEFAULT_EXPLICIT_WAIT);
    }

    /**
     * Returns the page load timeout in seconds.
     *
     * @return page load timeout seconds
     */
    public int getPageLoadTimeout() {
        return getInt(FrameworkConstants.KEY_PAGE_LOAD_TIMEOUT, FrameworkConstants.DEFAULT_PAGE_LOAD_TIMEOUT);
    }

    /**
     * Returns whether a screenshot should be captured on test failure.
     *
     * @return {@code true} if screenshot-on-failure is enabled
     */
    public boolean isScreenshotOnFailure() {
        return getBoolean(FrameworkConstants.KEY_SCREENSHOT_ON_FAILURE, true);
    }

    /**
     * Returns whether a screenshot should be captured on test pass.
     *
     * @return {@code true} if screenshot-on-pass is enabled
     */
    public boolean isScreenshotOnPass() {
        return getBoolean(FrameworkConstants.KEY_SCREENSHOT_ON_PASS, false);
    }

    /**
     * Returns the retry count for flaky test re-runs.
     *
     * @return retry count
     */
    public int getRetryCount() {
        return getInt(FrameworkConstants.KEY_RETRY_COUNT, FrameworkConstants.DEFAULT_RETRY_COUNT);
    }
}
