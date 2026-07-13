package enums;

import exceptions.FrameworkException;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Represents the supported browser types for WebDriver instantiation.
 *
 * <p>Use {@link #fromString(String)} to resolve a browser from a configuration
 * string value, avoiding raw string comparisons throughout the framework.</p>
 *
 * <p>Supported values (case-insensitive): {@code chrome}, {@code firefox}, {@code edge}.</p>
 */
public enum BrowserType {

    CHROME("chrome"),
    FIREFOX("firefox"),
    EDGE("edge");

    private final String configValue;

    BrowserType(String configValue) {
        this.configValue = configValue;
    }

    /**
     * Returns the lowercase string value as it appears in {@code config.properties}.
     *
     * @return the config string representation of this browser
     */
    public String getConfigValue() {
        return configValue;
    }

    /**
     * Resolves a {@link BrowserType} from a raw configuration string.
     *
     * <p>Matching is case-insensitive and trims surrounding whitespace.</p>
     *
     * @param value the raw browser string (e.g. {@code "chrome"}, {@code "FIREFOX"})
     * @return the matching {@link BrowserType}
     * @throws FrameworkException if the value does not match any supported browser
     */
    public static BrowserType fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new FrameworkException("Browser value must not be null or blank.");
        }
        String normalised = value.trim().toLowerCase();
        return Arrays.stream(values())
                .filter(b -> b.configValue.equals(normalised))
                .findFirst()
                .orElseThrow(() -> new FrameworkException(
                        "Unsupported browser: '" + value + "'. Supported values: " +
                        Arrays.stream(values())
                              .map(BrowserType::getConfigValue)
                              .collect(Collectors.joining(", "))));
    }
}
