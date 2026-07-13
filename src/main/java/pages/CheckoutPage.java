package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utilities.WaitUtils;

/**
 * Page Object for the SauceDemo checkout flow.
 *
 * <p>Covers three screens:</p>
 * <ul>
 *   <li>Step One — customer information form ({@code /checkout-step-one.html})</li>
 *   <li>Step Two — order overview ({@code /checkout-step-two.html})</li>
 *   <li>Complete — order confirmation ({@code /checkout-complete.html})</li>
 * </ul>
 */
public class CheckoutPage {

    private final WebDriver driver;

    // ── Step One locators ──────────────────────────────────────────────────────

    private static final By FIRST_NAME_INPUT  = By.id("first-name");
    private static final By LAST_NAME_INPUT   = By.id("last-name");
    private static final By POSTAL_CODE_INPUT = By.id("postal-code");
    private static final By CONTINUE_BUTTON   = By.id("continue");
    private static final By STEP_ONE_ERROR    = By.cssSelector("[data-test='error']");

    // ── Step Two locators ──────────────────────────────────────────────────────

    private static final By FINISH_BUTTON     = By.id("finish");
    private static final By SUMMARY_TOTAL     = By.cssSelector(".summary_total_label");
    private static final By SUMMARY_ITEMS     = By.cssSelector(".cart_item");
    private static final By CANCEL_BUTTON     = By.id("cancel");

    // ── Complete page locators ─────────────────────────────────────────────────

    private static final By COMPLETE_HEADER   = By.cssSelector(".complete-header");
    private static final By COMPLETE_TEXT     = By.cssSelector(".complete-text");
    private static final By BACK_HOME_BUTTON  = By.id("back-to-products");

    // ── Page title (shared across steps) ──────────────────────────────────────

    private static final By PAGE_TITLE        = By.cssSelector(".title");

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
    }

    // ── Step One actions ───────────────────────────────────────────────────────

    /**
     * Fills in the customer information form on checkout step one.
     *
     * @param firstName  customer first name
     * @param lastName   customer last name
     * @param postalCode delivery postal code
     * @return this page (fluent)
     */
    public CheckoutPage enterCustomerInfo(String firstName, String lastName, String postalCode) {
        WaitUtils.waitForVisibility(driver, FIRST_NAME_INPUT).clear();
        WaitUtils.waitForVisibility(driver, FIRST_NAME_INPUT).sendKeys(firstName);
        WaitUtils.waitForVisibility(driver, LAST_NAME_INPUT).clear();
        WaitUtils.waitForVisibility(driver, LAST_NAME_INPUT).sendKeys(lastName);
        WaitUtils.waitForVisibility(driver, POSTAL_CODE_INPUT).clear();
        WaitUtils.waitForVisibility(driver, POSTAL_CODE_INPUT).sendKeys(postalCode);
        return this;
    }

    /**
     * Clicks the Continue button on step one to advance to the order overview.
     *
     * @return this page (fluent — still on checkout flow)
     */
    public CheckoutPage clickContinue() {
        WaitUtils.waitForClickability(driver, CONTINUE_BUTTON).click();
        return this;
    }

    /**
     * Clicks Cancel on step two and returns to the inventory page.
     *
     * @return a new {@link InventoryPage}
     */
    public InventoryPage cancelCheckout() {
        WaitUtils.waitForClickability(driver, CANCEL_BUTTON).click();
        return new InventoryPage(driver);
    }

    // ── Step Two actions ───────────────────────────────────────────────────────

    /**
     * Clicks the Finish button on the order overview to complete the purchase.
     *
     * @return this page (now on the complete screen)
     */
    public CheckoutPage clickFinish() {
        WaitUtils.waitForClickability(driver, FINISH_BUTTON).click();
        return this;
    }

    /**
     * Navigates back to the products page from the order confirmation screen.
     *
     * @return a new {@link InventoryPage}
     */
    public InventoryPage backToProducts() {
        WaitUtils.waitForClickability(driver, BACK_HOME_BUTTON).click();
        return new InventoryPage(driver);
    }

    // ── Queries ────────────────────────────────────────────────────────────────

    /**
     * Returns the current page title (e.g. {@code "Checkout: Your Information"}).
     *
     * @return title string
     */
    public String getPageTitle() {
        return WaitUtils.waitForVisibility(driver, PAGE_TITLE).getText();
    }

    /**
     * Returns the error message text on step one (e.g. "First Name is required").
     *
     * @return error message string
     */
    public String getStepOneError() {
        return WaitUtils.waitForVisibility(driver, STEP_ONE_ERROR).getText();
    }

    /**
     * Returns {@code true} if the step-one error banner is displayed.
     *
     * @return {@code true} if error is visible
     */
    public boolean isStepOneErrorDisplayed() {
        try {
            return WaitUtils.waitForVisibility(driver, STEP_ONE_ERROR).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns the order total label text from the overview page
     * (e.g. {@code "Total: $43.18"}).
     *
     * @return total label string
     */
    public String getOrderTotal() {
        return WaitUtils.waitForVisibility(driver, SUMMARY_TOTAL).getText();
    }

    /**
     * Returns the number of line items shown on the order overview.
     *
     * @return item count
     */
    public int getOverviewItemCount() {
        try {
            return WaitUtils.waitForPresenceOfAll(driver, SUMMARY_ITEMS).size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Returns the confirmation header text on the complete page
     * (e.g. {@code "Thank you for your order!"}).
     *
     * @return confirmation header string
     */
    public String getConfirmationHeader() {
        return WaitUtils.waitForVisibility(driver, COMPLETE_HEADER).getText();
    }

    /**
     * Returns the confirmation body text on the complete page.
     *
     * @return confirmation body string
     */
    public String getConfirmationText() {
        return WaitUtils.waitForVisibility(driver, COMPLETE_TEXT).getText();
    }

    /**
     * Returns {@code true} if the order confirmation header is visible.
     *
     * @return {@code true} if order was completed successfully
     */
    public boolean isOrderConfirmed() {
        try {
            return WaitUtils.waitForVisibility(driver, COMPLETE_HEADER).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
