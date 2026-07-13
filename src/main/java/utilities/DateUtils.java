package utilities;

import constants.FrameworkConstants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility class for date and time operations used across the framework.
 *
 * <p>All methods are stateless and static. Formats are centralised in
 * {@link FrameworkConstants} to ensure consistency across reports,
 * file names, and log entries.</p>
 *
 * <p>This class must never be instantiated.</p>
 */
public final class DateUtils {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern(FrameworkConstants.DATE_FORMAT);

    private static final DateTimeFormatter TIMESTAMP_FMT =
            DateTimeFormatter.ofPattern(FrameworkConstants.TIMESTAMP_FORMAT);

    private static final DateTimeFormatter DATETIME_FMT =
            DateTimeFormatter.ofPattern(FrameworkConstants.DATETIME_FORMAT);

    private DateUtils() {}

    /**
     * Returns the current date formatted as {@code yyyy-MM-dd}.
     *
     * <p>Suitable for use in report titles and log entries.</p>
     *
     * @return current date string, e.g. {@code "2025-07-13"}
     */
    public static String currentDate() {
        return LocalDate.now().format(DATE_FMT);
    }

    /**
     * Returns the current timestamp formatted as {@code yyyy-MM-dd_HH-mm-ss-SSS}.
     *
     * <p>Safe for use in file names — contains no characters illegal on any OS.</p>
     *
     * @return current timestamp string, e.g. {@code "2025-07-13_14-35-22-847"}
     */
    public static String timestamp() {
        return LocalDateTime.now().format(TIMESTAMP_FMT);
    }

    /**
     * Returns the current date-time formatted as {@code yyyy-MM-dd HH:mm:ss}.
     *
     * <p>Suitable for display in Extent Reports and console output.</p>
     *
     * @return current date-time string, e.g. {@code "2025-07-13 14:35:22"}
     */
    public static String currentDateTime() {
        return LocalDateTime.now().format(DATETIME_FMT);
    }

    /**
     * Formats a given {@link LocalDateTime} using the timestamp pattern
     * ({@code yyyy-MM-dd_HH-mm-ss-SSS}).
     *
     * @param dateTime the date-time to format; must not be {@code null}
     * @return formatted timestamp string
     */
    public static String format(LocalDateTime dateTime) {
        return dateTime.format(TIMESTAMP_FMT);
    }

    /**
     * Formats a given {@link LocalDate} using the date pattern ({@code yyyy-MM-dd}).
     *
     * @param date the date to format; must not be {@code null}
     * @return formatted date string
     */
    public static String format(LocalDate date) {
        return date.format(DATE_FMT);
    }
}
