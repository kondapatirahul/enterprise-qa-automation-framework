package listeners;

import config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IAnnotationTransformer;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Automatic retry analyser for flaky test recovery.
 *
 * <h2>Design</h2>
 * <p>Implements both {@link IRetryAnalyzer} and {@link IAnnotationTransformer}:</p>
 * <ul>
 *   <li>{@link IRetryAnalyzer} — decides whether a failed test should be retried.</li>
 *   <li>{@link IAnnotationTransformer} — injects itself as the retry analyser on
 *       every {@code @Test} method at suite startup, so no per-test annotation is needed.</li>
 * </ul>
 *
 * <h2>Configuration</h2>
 * <p>The maximum retry count is read from {@code retry.count} in {@code config.properties}
 * (default: {@code 1}). Override at runtime with {@code -Dretry.count=2}.</p>
 *
 * <h2>Registration</h2>
 * <p>Register in {@code testng.xml} — the transformer hook fires before tests run:</p>
 * <pre>{@code
 * <listeners>
 *   <listener class-name="listeners.RetryListener"/>
 * </listeners>
 * }</pre>
 */
public class RetryListener implements IRetryAnalyzer, IAnnotationTransformer {

    private static final Logger log = LogManager.getLogger(RetryListener.class);

    /** Per-instance retry counter — each test method gets its own {@link RetryListener} instance. */
    private int retryCount = 0;

    // ── IRetryAnalyzer ─────────────────────────────────────────────────────────

    /**
     * Called by TestNG after each test failure to decide whether to retry.
     *
     * <p>Returns {@code true} (retry) while {@code retryCount} is below the
     * configured maximum. Returns {@code false} once the limit is reached,
     * allowing TestNG to mark the test as finally failed.</p>
     *
     * @param result the result of the failed test attempt
     * @return {@code true} if the test should be retried; {@code false} otherwise
     */
    @Override
    public boolean retry(ITestResult result) {
        int maxRetries = ConfigReader.getInstance().getRetryCount();
        if (retryCount < maxRetries) {
            retryCount++;
            log.warn("Retrying test '{}' — attempt {}/{}",
                    result.getMethod().getMethodName(), retryCount, maxRetries);
            return true;
        }
        log.warn("Test '{}' exhausted all {} retry attempt(s) — marking as FAILED",
                result.getMethod().getMethodName(), maxRetries);
        return false;
    }

    // ── IAnnotationTransformer ─────────────────────────────────────────────────

    /**
     * Injects this class as the {@link IRetryAnalyzer} on every {@code @Test} method
     * that does not already have one configured.
     *
     * <p>Called by TestNG once per test method during suite initialisation,
     * before any test runs.</p>
     *
     * @param annotation  the {@code @Test} annotation instance to modify
     * @param testClass   the class containing the test (unused)
     * @param testConstructor the constructor of the test class (unused)
     * @param testMethod  the test method being transformed (unused)
     */
    @Override
    public void transform(ITestAnnotation annotation,
                          Class testClass,
                          Constructor testConstructor,
                          Method testMethod) {
        if (annotation.getRetryAnalyzerClass() == null) {
            annotation.setRetryAnalyzer(RetryListener.class);
        }
    }
}
