package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utilities.WaitUtils;

import java.util.List;

/**
 * Page Object for the SauceDemo cart page ({@code /cart.html}).
 *
 * <p>Covers cart item inspection, item removal, and navigation
 * to checkout or back to the inventory.</p>
 */
public class CartPage {

    private final WebDriver driver;

    // ── Locators ───────────────────────────────────────────────────────────────

    private static final By PAGE_TITLE        = By.cssSelector(".title");
    private static final By CART_ITEMS        = By.cssSelector(".cart_item");
    private static final By ITEM_NAMES        = By.cssSelector(".inventory_item_name");
    private static final By CHECKOUT_BUTTON   = By.id("checkout");
    private static final By CONTINUE_SHOPPING = By.id("continue-shopping");

    /** Dynamic locator: "Remove" button for a specific product in the cart. */
    private static By removeBtn(String productId) {
        return By.cssSelector("[data-test='remove-" + productId + "']");
    }

    public CartPage(WebDriver driver) {
        this.driver = driver;
    }

    // ── Actions ────────────────────────────────────────────────────────────────

    /**
     * Removes a product from the cart by its product ID slug.
     *
     * @param productId the product slug
     * @return this page (fluent)
     */
    public CartPage removeItem(String productId) {
        WaitUtils.waitForClickability(driver, removeBtn(productId)).click();
        return this;
    }

    /**
     * Clicks the Checkout button to proceed to checkout step one.
     *
     * @return a new {@link CheckoutPage}
     */
    public CheckoutPage proceedToCheckout() {
        WaitUtils.waitForClickability(driver, CHECKOUT_BUTTON).click();
        return new CheckoutPage(driver);
    }

    /**
     * Clicks "Continue Shopping" to return to the inventory page.
     *
     * @return a new {@link InventoryPage}
     */
    public InventoryPage continueShopping() {
        WaitUtils.waitForClickability(driver, CONTINUE_SHOPPING).click();
        return new InventoryPage(driver);
    }

    // ── Queries ────────────────────────────────────────────────────────────────

    /**
     * Returns the page title text (e.g. {@code "Your Cart"}).
     *
     * @return title string
     */
    public String getPageTitle() {
        return WaitUtils.waitForVisibility(driver, PAGE_TITLE).getText();
    }

    /**
     * Returns the number of line items currently in the cart.
     *
     * @return item count (0 if cart is empty)
     */
    public int getCartItemCount() {
        try {
            List<WebElement> items = WaitUtils.waitForPresenceOfAll(driver, CART_ITEMS);
            return items.size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Returns the names of all products currently in the cart.
     *
     * @return list of product name strings; empty list if cart is empty
     */
    public List<String> getCartItemNames() {
        try {
            List<WebElement> elements = WaitUtils.waitForPresenceOfAll(driver, ITEM_NAMES);
            return elements.stream().map(WebElement::getText).toList();
        } catch (Exception e) {
            return List.of();
        }
    }

    /**
     * Returns {@code true} if the cart contains no items.
     *
     * @return {@code true} if cart is empty
     */
    public boolean isCartEmpty() {
        return getCartItemCount() == 0;
    }

    /**
     * Returns {@code true} if the cart contains a product with the given name.
     *
     * @param productName the exact product name to look for
     * @return {@code true} if found
     */
    public boolean containsItem(String productName) {
        return getCartItemNames().contains(productName);
    }
}
