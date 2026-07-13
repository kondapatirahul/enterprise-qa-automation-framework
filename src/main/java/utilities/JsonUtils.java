package utilities;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * JSON read utility backed by Jackson {@link ObjectMapper}.
 *
 * <p>A single {@link ObjectMapper} instance is shared across all calls
 * (Jackson's ObjectMapper is thread-safe after configuration).
 * The mapper is configured to ignore unknown properties so that test data
 * files can evolve without breaking existing deserialisations.</p>
 *
 * <p>Supports reading from the file system or the classpath.</p>
 *
 * <p>This class must never be instantiated.</p>
 */
public final class JsonUtils {

    private static final Logger log = LogManager.getLogger(JsonUtils.class);

    /** Shared, thread-safe ObjectMapper instance. */
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private JsonUtils() {}

    // ── Public API ─────────────────────────────────────────────────────────────

    /**
     * Deserialises a JSON file into an instance of the given class.
     *
     * <pre>{@code
     * UserData users = JsonUtils.readValue("src/test/resources/users.json", UserData.class);
     * }</pre>
     *
     * @param filePath  path to the JSON file (file system or classpath)
     * @param valueType the target class to deserialise into
     * @param <T>       the target type
     * @return a populated instance of {@code T}
     * @throws FrameworkException if the file is not found or JSON is malformed
     */
    public static <T> T readValue(String filePath, Class<T> valueType) {
        log.debug("Deserialising JSON file '{}' into {}", filePath, valueType.getSimpleName());
        try (InputStream stream = openStream(filePath)) {
            T result = MAPPER.readValue(stream, valueType);
            log.debug("Successfully deserialised: {}", valueType.getSimpleName());
            return result;
        } catch (FrameworkException e) {
            throw e;
        } catch (IOException e) {
            throw new FrameworkException(
                    "Failed to deserialise JSON file '" + filePath + "' into "
                    + valueType.getSimpleName(), e);
        }
    }

    /**
     * Deserialises a JSON file using a {@link TypeReference} for generic types
     * such as {@code List<T>} or {@code Map<String, T>}.
     *
     * <pre>{@code
     * List<User> users = JsonUtils.readValue("users.json", new TypeReference<List<User>>() {});
     * }</pre>
     *
     * @param filePath      path to the JSON file (file system or classpath)
     * @param typeReference Jackson type reference for the target generic type
     * @param <T>           the target type
     * @return a populated instance of {@code T}
     * @throws FrameworkException if the file is not found or JSON is malformed
     */
    public static <T> T readValue(String filePath, TypeReference<T> typeReference) {
        log.debug("Deserialising JSON file '{}' with TypeReference", filePath);
        try (InputStream stream = openStream(filePath)) {
            T result = MAPPER.readValue(stream, typeReference);
            log.debug("Successfully deserialised with TypeReference");
            return result;
        } catch (FrameworkException e) {
            throw e;
        } catch (IOException e) {
            throw new FrameworkException(
                    "Failed to deserialise JSON file '" + filePath + "'", e);
        }
    }

    /**
     * Reads a JSON file and returns its content as a raw JSON string.
     *
     * <p>Useful for logging or passing raw JSON to API requests.</p>
     *
     * @param filePath path to the JSON file (file system or classpath)
     * @return the raw JSON string content
     * @throws FrameworkException if the file is not found or cannot be read
     */
    public static String readAsString(String filePath) {
        log.debug("Reading JSON file as string: {}", filePath);
        try (InputStream stream = openStream(filePath)) {
            return new String(stream.readAllBytes());
        } catch (FrameworkException e) {
            throw e;
        } catch (IOException e) {
            throw new FrameworkException("Failed to read JSON file as string: " + filePath, e);
        }
    }

    /**
     * Serialises an object to a pretty-printed JSON string.
     *
     * <p>Useful for logging request/response payloads in test reports.</p>
     *
     * @param object the object to serialise; must not be {@code null}
     * @return pretty-printed JSON string
     * @throws FrameworkException if serialisation fails
     */
    public static String toJson(Object object) {
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(object);
        } catch (IOException e) {
            throw new FrameworkException(
                    "Failed to serialise object to JSON: " + object.getClass().getSimpleName(), e);
        }
    }

    // ── Internal helpers ───────────────────────────────────────────────────────

    /**
     * Opens an {@link InputStream} for the given path, checking the file system
     * first and falling back to the classpath.
     *
     * @param filePath path to the JSON file
     * @return an open {@link InputStream}
     * @throws FrameworkException if the file is not found on either source
     */
    private static InputStream openStream(String filePath) {
        if (Files.exists(Paths.get(filePath))) {
            try {
                return Files.newInputStream(Paths.get(filePath));
            } catch (IOException e) {
                throw new FrameworkException("Cannot open file: " + filePath, e);
            }
        }
        InputStream classpathStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(filePath);
        if (classpathStream == null) {
            throw new FrameworkException("JSON file not found: " + filePath);
        }
        return classpathStream;
    }
}
