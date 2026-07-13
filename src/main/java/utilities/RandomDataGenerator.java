package utilities;

import constants.FrameworkConstants;

import java.security.SecureRandom;
import java.util.UUID;

/**
 * Generates random test data for use in data-driven and exploratory tests.
 *
 * <p>Uses {@link SecureRandom} for unpredictability and {@link UUID} for
 * guaranteed uniqueness. No third-party libraries are required.</p>
 *
 * <p>All generated values are realistic enough to pass basic UI validation
 * (correct format, length, character set) without being real personal data.</p>
 *
 * <p>This class must never be instantiated.</p>
 */
public final class RandomDataGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final String LOWER   = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPER   = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS  = "0123456789";
    private static final String SPECIAL = "!@#$%^&*";
    private static final String ALL_CHARS = LOWER + UPPER + DIGITS + SPECIAL;

    private static final String[] FIRST_NAMES = {
        "Alice", "Bob", "Carol", "David", "Eve", "Frank", "Grace", "Henry",
        "Iris", "Jack", "Karen", "Leo", "Mia", "Noah", "Olivia", "Paul",
        "Quinn", "Rachel", "Sam", "Tara", "Uma", "Victor", "Wendy", "Xander"
    };

    private static final String[] LAST_NAMES = {
        "Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller",
        "Davis", "Wilson", "Moore", "Taylor", "Anderson", "Thomas", "Jackson",
        "White", "Harris", "Martin", "Thompson", "Young", "Robinson"
    };

    private RandomDataGenerator() {}

    // ── Name ───────────────────────────────────────────────────────────────────

    /**
     * Returns a random first name from a curated list.
     *
     * @return a random first name, e.g. {@code "Alice"}
     */
    public static String firstName() {
        return FIRST_NAMES[RANDOM.nextInt(FIRST_NAMES.length)];
    }

    /**
     * Returns a random last name from a curated list.
     *
     * @return a random last name, e.g. {@code "Smith"}
     */
    public static String lastName() {
        return LAST_NAMES[RANDOM.nextInt(LAST_NAMES.length)];
    }

    /**
     * Returns a random full name ({@code firstName lastName}).
     *
     * @return a random full name, e.g. {@code "Alice Smith"}
     */
    public static String fullName() {
        return firstName() + " " + lastName();
    }

    // ── Email ──────────────────────────────────────────────────────────────────

    /**
     * Generates a unique email address using a UUID-based local part.
     *
     * <p>Format: {@code test_<8-char-uuid>@testmail.qa}</p>
     *
     * <p>The domain is defined in {@link FrameworkConstants#RANDOM_EMAIL_DOMAIN}
     * and is guaranteed not to be a real deliverable address.</p>
     *
     * @return a unique email string, e.g. {@code "test_a1b2c3d4@testmail.qa"}
     */
    public static String email() {
        String localPart = "test_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return localPart + "@" + FrameworkConstants.RANDOM_EMAIL_DOMAIN;
    }

    /**
     * Generates a unique email address using a given name as the local part prefix.
     *
     * <p>Format: {@code <sanitisedName>_<4-char-uuid>@testmail.qa}</p>
     *
     * @param name the name to use as the local part prefix (spaces replaced with dots)
     * @return a unique email string, e.g. {@code "alice.smith_a1b2@testmail.qa"}
     */
    public static String email(String name) {
        String localPart = name.toLowerCase().replaceAll("\\s+", ".")
                + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 4);
        return localPart + "@" + FrameworkConstants.RANDOM_EMAIL_DOMAIN;
    }

    // ── Phone ──────────────────────────────────────────────────────────────────

    /**
     * Generates a random US-format phone number.
     *
     * <p>Format: {@code +1-XXX-XXX-XXXX} where the area code starts with 2–9
     * and the exchange starts with 2–9 (NANP-compliant structure).</p>
     *
     * @return a formatted phone number string, e.g. {@code "+1-415-555-7823"}
     */
    public static String phoneNumber() {
        int areaCode  = 200 + RANDOM.nextInt(800);   // 200–999
        int exchange  = 200 + RANDOM.nextInt(800);   // 200–999
        int subscriber = 1000 + RANDOM.nextInt(9000); // 1000–9999
        return String.format("+1-%d-%d-%d", areaCode, exchange, subscriber);
    }

    /**
     * Generates a random phone number with a custom country code.
     *
     * @param countryCode the numeric country code (e.g. {@code 44} for UK)
     * @return a formatted phone number string, e.g. {@code "+44-7911-123456"}
     */
    public static String phoneNumber(int countryCode) {
        int part1 = 7000 + RANDOM.nextInt(1000);
        int part2 = 100000 + RANDOM.nextInt(900000);
        return String.format("+%d-%d-%d", countryCode, part1, part2);
    }

    // ── Password ───────────────────────────────────────────────────────────────

    /**
     * Generates a random password meeting common complexity requirements.
     *
     * <p>Guarantees at least one character from each of: uppercase, lowercase,
     * digit, and special character. Total length is
     * {@link FrameworkConstants#PASSWORD_MIN_LENGTH} characters.</p>
     *
     * @return a random password string
     */
    public static String password() {
        return password(FrameworkConstants.PASSWORD_MIN_LENGTH);
    }

    /**
     * Generates a random password of the specified length.
     *
     * <p>Guarantees at least one character from each of: uppercase, lowercase,
     * digit, and special character. Remaining characters are drawn from the
     * full character pool.</p>
     *
     * @param length the desired password length; must be at least 4
     * @return a random password string of the given length
     * @throws IllegalArgumentException if {@code length} is less than 4
     */
    public static String password(int length) {
        if (length < 4) {
            throw new IllegalArgumentException("Password length must be at least 4, got: " + length);
        }
        char[] pwd = new char[length];
        // Guarantee one of each required character class
        pwd[0] = randomChar(UPPER);
        pwd[1] = randomChar(LOWER);
        pwd[2] = randomChar(DIGITS);
        pwd[3] = randomChar(SPECIAL);
        // Fill remaining positions from the full pool
        for (int i = 4; i < length; i++) {
            pwd[i] = randomChar(ALL_CHARS);
        }
        // Shuffle to avoid predictable positions
        shuffle(pwd);
        return new String(pwd);
    }

    // ── UUID / Unique identifiers ──────────────────────────────────────────────

    /**
     * Returns a random UUID string (lowercase, with hyphens).
     *
     * @return a UUID string, e.g. {@code "550e8400-e29b-41d4-a716-446655440000"}
     */
    public static String uuid() {
        return UUID.randomUUID().toString();
    }

    /**
     * Returns a short unique alphanumeric identifier (8 characters).
     *
     * <p>Suitable for use as a unique suffix in test data names.</p>
     *
     * @return an 8-character alphanumeric string
     */
    public static String shortId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    // ── Internal helpers ───────────────────────────────────────────────────────

    /**
     * Returns a random character from the given character pool string.
     *
     * @param pool the string of characters to pick from
     * @return a single random character
     */
    private static char randomChar(String pool) {
        return pool.charAt(RANDOM.nextInt(pool.length()));
    }

    /**
     * Fisher-Yates shuffle for a {@code char} array.
     *
     * @param array the array to shuffle in place
     */
    private static void shuffle(char[] array) {
        for (int i = array.length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            char tmp = array[i];
            array[i] = array[j];
            array[j] = tmp;
        }
    }
}
