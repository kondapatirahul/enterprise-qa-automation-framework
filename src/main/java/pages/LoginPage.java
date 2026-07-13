package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utilities.WaitUtils;

/**
 * Page Object for the SauceDemo login screen ({@code /}).
 *
 * <p>Encapsulates all locators and user interactions on the login page.
 * No raw {@code driver.findElement()} calls appear outside this class.</p>
 */
public class LoginPage {

    private final WebDriver driver;

    // ── Locators ───────────────────────────────────────────────────────────────

    private static final By USERNAME_INPUT  = By.id("user-name");
    private static final By PASSWORD_INPUT  = By.id("password");
    private static final By LOGIN_BUTTON    = By.id("login-button");
    private static final By ERROR_MESSAGE   = By.cssSelector("[data-test='error']");
    private static final By ERROR_BUTTON    = By.cssSelector(".error-button");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    // ── Actions ────────────────────────────────────────────────────────────────

    /**
     * Enters the given username into the username field.
     *
     * @param username the username to type
     * @return this page (fluent)
     */
    public LoginPage enterUsername(String username) {
        WaitUtils.waitForVisibility(driver, USERNAME_INPUT).clear();
        driver.findElement(USERNAME_INPUT).sendKeys(username);
        return this;
    }

    /**
     * Enters the given password into the password field.
     *
     * @param password the password to type
     * @return this page (fluent)
     */
    public LoginPage enterPassword(String password) {
        WaitUtils.waitForVisibility(driver, PASSWORD_INPUT).clear();
        driver.findElement(PASSWORD_INPUT).sendKeys(password);
        return this;
    }

    /**
     * Clicks the Login button.
     *
     * @return this page (fluent — caller decides which page to cast to)
     */
    public LoginPage clickLogin() {
        WaitUtils.waitForClickability(driver, LOGIN_BUTTON).click();
        return this;
    }

    /**
     * Performs a full login sequence: username → password → click.
     *
     * @param username the username
     * @param password the password
     * @return a new {@link InventoryPage} representing the post-login state
     */
    public InventoryPage loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return new InventoryPage(driver);
    }

    /**
     * Performs a login that is expected to fail (wrong credentials / locked user).
     *
     * @param username the username
     * @param password the password
     * @return this page so callers can assert the error message
     */
    public LoginPage loginExpectingFailure(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return this;
    }

    // ── Queries ────────────────────────────────────────────────────────────────

    /**
     * Returns the text of the error message banner.
     *
     * @return error message string
     */
    public String getErrorMessage() {
        return WaitUtils.waitForVisibility(driver, ERROR_MESSAGE).getText();
    }

    /**
     * Returns {@code true} if the error message banner is currently displayed.
     *
     * @return {@code true} if error is visible
     */
    public boolean isErrorDisplayed() {
        try {
            return WaitUtils.waitForVisibility(driver, ERROR_MESSAGE).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns {@code true} if the login button is present on the page.
     *
     * @return {@code true} if on the login page
     */
    public boolean isOnLoginPage() {
        try {
            return WaitUtils.waitForPresence(driver, LOGIN_BUTTON).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
