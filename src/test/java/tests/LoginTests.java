package tests;

import base.BaseTest;
import dataproviders.LoginDataProvider;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.InventoryPage;
import pages.LoginPage;

/**
 * Login test suite for SauceDemo.
 *
 * <h2>Data Sources</h2>
 * <ul>
 *   <li><b>JSON</b> ({@code users.json}) — active users for positive login;
 *       locked user for locked-account test.</li>
 *   <li><b>Excel</b> ({@code testdata.xlsx / LoginTests}) — positive login rows,
 *       negative login rows with expected error fragments, locked user row.</li>
 * </ul>
 *
 * <p>Zero hardcoded credentials or expected strings exist in this class.
 * All values are injected by {@link LoginDataProvider}.</p>
 */
@Feature("Authentication")
public class LoginTests extends BaseTest {

    private static final String PRODUCTS_TITLE     = "Products";
    private static final String LOGIN_URL_FRAGMENT = "saucedemo.com";

    // ── Positive login — JSON source ───────────────────────────────────────────

    /**
     * Verifies every active user from {@code users.json} can log in and reach the Products page.
     */
    @Test(groups = { "smoke", "regression" },
          dataProvider = "activeUsersFromJson",
          dataProviderClass = LoginDataProvider.class,
          description = "Every active user from users.json can log in successfully")
    @Story("Positive Login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Data-driven (JSON): each active user should reach the inventory page after login.")
    public void activeUserLoginFromJson(String username, String password, String role) {
        logStep("Login as role='" + role + "', user='" + username + "' [source: users.json]");
        InventoryPage inventoryPage = new LoginPage(getDriver()).loginAs(username, password);

        logStep("Assert Products page is displayed");
        Assert.assertTrue(inventoryPage.isOnInventoryPage(),
                "User '" + username + "' (role=" + role + ") should reach the inventory page");
        Assert.assertEquals(inventoryPage.getPageTitle(), PRODUCTS_TITLE,
                "Page title should be 'Products' for user: " + username);
    }

    // ── Positive login — Excel source ──────────────────────────────────────────

    /**
     * Verifies every positive-login row from {@code testdata.xlsx} reaches the Products page.
     */
    @Test(groups = { "regression" },
          dataProvider = "positiveLoginFromExcel",
          dataProviderClass = LoginDataProvider.class,
          description = "Every positive-login row from testdata.xlsx reaches the Products page")
    @Story("Positive Login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Data-driven (Excel): each positive row should reach the inventory page after login.")
    public void positiveLoginFromExcel(String username, String password) {
        logStep("Login as '" + username + "' [source: testdata.xlsx / LoginTests]");
        InventoryPage inventoryPage = new LoginPage(getDriver()).loginAs(username, password);

        logStep("Assert Products page is displayed");
        Assert.assertTrue(inventoryPage.isOnInventoryPage(),
                "User '" + username + "' should reach the inventory page");
    }

    // ── Negative login — Excel source ──────────────────────────────────────────

    /**
     * Verifies every negative-login row from {@code testdata.xlsx} shows the correct error.
     */
    @Test(groups = { "smoke", "regression" },
          dataProvider = "negativeLoginFromExcel",
          dataProviderClass = LoginDataProvider.class,
          description = "Every negative-login row from testdata.xlsx shows the correct error message")
    @Story("Negative Login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Data-driven (Excel): each invalid credential pair should show a matching error.")
    public void negativeLoginFromExcel(String username, String password, String expectedError) {
        logStep("Attempt login: username='" + username + "' [source: testdata.xlsx / LoginTests]");
        LoginPage loginPage = new LoginPage(getDriver()).loginExpectingFailure(username, password);

        logStep("Assert error banner is visible");
        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error banner should be visible for username='" + username + "'");

        logStep("Assert error contains: '" + expectedError + "'");
        Assert.assertTrue(loginPage.getErrorMessage().contains(expectedError),
                "Error should contain '" + expectedError
                + "' but was: '" + loginPage.getErrorMessage() + "'");
    }

    // ── Locked user — JSON source ──────────────────────────────────────────────

    /**
     * Verifies the locked user from {@code users.json} sees the locked-account error.
     */
    @Test(groups = { "smoke", "regression" },
          dataProvider = "lockedUserFromJson",
          dataProviderClass = LoginDataProvider.class,
          description = "Locked user from users.json sees the locked-out error message")
    @Story("Locked User")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Data-driven (JSON): locked_out_user should see the locked-account error.")
    public void lockedUserFromJson(String username, String password, String expectedError) {
        logStep("Attempt login as locked user: '" + username + "' [source: users.json]");
        LoginPage loginPage = new LoginPage(getDriver()).loginExpectingFailure(username, password);

        logStep("Assert error banner is visible");
        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error banner should be visible for locked user '" + username + "'");

        logStep("Assert locked-out error: '" + expectedError + "'");
        Assert.assertTrue(loginPage.getErrorMessage().contains(expectedError),
                "Error should contain '" + expectedError
                + "' but was: '" + loginPage.getErrorMessage() + "'");
    }

    // ── Locked user — Excel source ─────────────────────────────────────────────

    /**
     * Verifies the locked user row from {@code testdata.xlsx} sees the locked-account error.
     */
    @Test(groups = { "regression" },
          dataProvider = "lockedUserFromExcel",
          dataProviderClass = LoginDataProvider.class,
          description = "Locked user row from testdata.xlsx sees the locked-out error message")
    @Story("Locked User")
    @Severity(SeverityLevel.NORMAL)
    @Description("Data-driven (Excel): locked row should show the locked-account error.")
    public void lockedUserFromExcel(String username, String password, String expectedError) {
        logStep("Attempt login as locked user: '" + username + "' [source: testdata.xlsx]");
        LoginPage loginPage = new LoginPage(getDriver()).loginExpectingFailure(username, password);

        logStep("Assert error banner is visible");
        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error banner should be visible for locked user '" + username + "'");

        logStep("Assert locked-out error: '" + expectedError + "'");
        Assert.assertTrue(loginPage.getErrorMessage().contains(expectedError),
                "Error should contain '" + expectedError
                + "' but was: '" + loginPage.getErrorMessage() + "'");
    }

    // ── Logout ─────────────────────────────────────────────────────────────────

    /**
     * Verifies the standard user (from JSON) can log out and return to the login page.
     */
    @Test(groups = { "smoke", "regression" },
          dataProvider = "activeUsersFromJson",
          dataProviderClass = LoginDataProvider.class,
          description = "Active users from users.json can log out and return to the login page")
    @Story("Logout")
    @Severity(SeverityLevel.NORMAL)
    @Description("Data-driven (JSON): each active user should be able to log out successfully.")
    public void logoutReturnsToLoginPage(String username, String password, String role) {
        logStep("Login as role='" + role + "', user='" + username + "'");
        InventoryPage inventoryPage = new LoginPage(getDriver()).loginAs(username, password);

        logStep("Assert inventory page is displayed before logout");
        Assert.assertTrue(inventoryPage.isOnInventoryPage(),
                "Should be on inventory page before logout for user: " + username);

        logStep("Click logout");
        LoginPage loggedOutPage = inventoryPage.logout();

        logStep("Assert login page is displayed after logout");
        Assert.assertTrue(loggedOutPage.isOnLoginPage(),
                "Login page should be displayed after logout for user: " + username);
        Assert.assertTrue(getDriver().getCurrentUrl().contains(LOGIN_URL_FRAGMENT),
                "URL should point to SauceDemo after logout");
    }
}
