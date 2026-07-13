package dataproviders;

import models.User;
import models.UserData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.DataProvider;
import utilities.ExcelUtils;
import utilities.JsonUtils;

import java.util.List;
import java.util.Map;

/**
 * TestNG {@link DataProvider} methods for login test scenarios.
 *
 * <h2>Data Sources</h2>
 * <ul>
 *   <li><b>JSON</b> — {@code users.json} via {@link JsonUtils}: positive login and locked-user tests.</li>
 *   <li><b>Excel</b> — {@code testdata.xlsx} sheet {@code LoginTests} via {@link ExcelUtils}:
 *       negative login tests with expected error fragments.</li>
 * </ul>
 *
 * <p>Zero hardcoded credential strings exist in this class or in any test class
 * that uses these providers.</p>
 */
public class LoginDataProvider {

    private static final Logger log = LogManager.getLogger(LoginDataProvider.class);

    private static final String USERS_JSON    = "users.json";
    private static final String EXCEL_FILE    = "testdata.xlsx";
    private static final String LOGIN_SHEET   = "LoginTests";

    // ── Excel column headers ───────────────────────────────────────────────────

    private static final String COL_TEST_TYPE = "TestType";
    private static final String COL_USERNAME  = "Username";
    private static final String COL_PASSWORD  = "Password";
    private static final String COL_EXPECTED  = "ExpectedResult";
    private static final String COL_EXECUTE   = "Execute";

    private LoginDataProvider() {}

    // ── JSON-backed providers ──────────────────────────────────────────────────

    /**
     * Provides credentials for all <b>active</b> users from {@code users.json}.
     *
     * <p>Each row: {@code { username, password, role }}</p>
     *
     * <p>Used by positive login tests to verify every active user can log in.</p>
     *
     * @return 2-D array — one row per active user
     */
    @DataProvider(name = "activeUsersFromJson", parallel = true)
    public static Object[][] activeUsersFromJson() {
        UserData userData = JsonUtils.readValue(USERS_JSON, UserData.class);
        List<User> active = userData.getActiveUsers();
        log.info("LoginDataProvider [activeUsersFromJson]: {} active users loaded from {}",
                active.size(), USERS_JSON);

        return active.stream()
                .map(u -> new Object[]{ u.getUsername(), u.getPassword(), u.getRole() })
                .toArray(Object[][]::new);
    }

    /**
     * Provides credentials for the <b>locked</b> user from {@code users.json}.
     *
     * <p>Each row: {@code { username, password, expectedErrorFragment }}</p>
     *
     * @return 2-D array — one row for the locked user
     */
    @DataProvider(name = "lockedUserFromJson", parallel = false)
    public static Object[][] lockedUserFromJson() {
        UserData userData = JsonUtils.readValue(USERS_JSON, UserData.class);
        User locked = userData.getByRole("locked");
        log.info("LoginDataProvider [lockedUserFromJson]: locked user '{}' loaded", locked.getUsername());

        return new Object[][] {
            { locked.getUsername(), locked.getPassword(), "Sorry, this user has been locked out" }
        };
    }

    // ── Excel-backed providers ─────────────────────────────────────────────────

    /**
     * Provides <b>positive</b> login rows from the {@code LoginTests} Excel sheet
     * where {@code TestType = positive} and {@code Execute = Yes}.
     *
     * <p>Each row: {@code { username, password }}</p>
     *
     * @return 2-D array — one row per executable positive test case
     */
    @DataProvider(name = "positiveLoginFromExcel", parallel = true)
    public static Object[][] positiveLoginFromExcel() {
        List<Map<String, String>> rows = ExcelUtils.readSheet(EXCEL_FILE, LOGIN_SHEET);
        Object[][] data = rows.stream()
                .filter(r -> "positive".equalsIgnoreCase(r.get(COL_TEST_TYPE)))
                .filter(r -> "Yes".equalsIgnoreCase(r.get(COL_EXECUTE)))
                .map(r -> new Object[]{ r.get(COL_USERNAME), r.get(COL_PASSWORD) })
                .toArray(Object[][]::new);
        log.info("LoginDataProvider [positiveLoginFromExcel]: {} rows loaded", data.length);
        return data;
    }

    /**
     * Provides <b>negative</b> login rows from the {@code LoginTests} Excel sheet
     * where {@code TestType = negative} and {@code Execute = Yes}.
     *
     * <p>Each row: {@code { username, password, expectedErrorFragment }}</p>
     *
     * @return 2-D array — one row per executable negative test case
     */
    @DataProvider(name = "negativeLoginFromExcel", parallel = true)
    public static Object[][] negativeLoginFromExcel() {
        List<Map<String, String>> rows = ExcelUtils.readSheet(EXCEL_FILE, LOGIN_SHEET);
        Object[][] data = rows.stream()
                .filter(r -> "negative".equalsIgnoreCase(r.get(COL_TEST_TYPE)))
                .filter(r -> "Yes".equalsIgnoreCase(r.get(COL_EXECUTE)))
                .map(r -> new Object[]{ r.get(COL_USERNAME), r.get(COL_PASSWORD), r.get(COL_EXPECTED) })
                .toArray(Object[][]::new);
        log.info("LoginDataProvider [negativeLoginFromExcel]: {} rows loaded", data.length);
        return data;
    }

    /**
     * Provides the <b>locked</b> user row from the {@code LoginTests} Excel sheet.
     *
     * <p>Each row: {@code { username, password, expectedErrorFragment }}</p>
     *
     * @return 2-D array — one row for the locked user scenario
     */
    @DataProvider(name = "lockedUserFromExcel", parallel = false)
    public static Object[][] lockedUserFromExcel() {
        List<Map<String, String>> rows = ExcelUtils.readSheet(EXCEL_FILE, LOGIN_SHEET);
        Object[][] data = rows.stream()
                .filter(r -> "locked".equalsIgnoreCase(r.get(COL_TEST_TYPE)))
                .filter(r -> "Yes".equalsIgnoreCase(r.get(COL_EXECUTE)))
                .map(r -> new Object[]{ r.get(COL_USERNAME), r.get(COL_PASSWORD), r.get(COL_EXPECTED) })
                .toArray(Object[][]::new);
        log.info("LoginDataProvider [lockedUserFromExcel]: {} rows loaded", data.length);
        return data;
    }
}
