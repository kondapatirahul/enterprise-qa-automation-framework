package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utilities.WaitUtils;

import java.util.List;

/**
 * Page Object for the SauceDemo inventory / products page ({@code /inventory.html}).
 *
 * <p>Covers product listing, add-to-cart, remove-from-cart, and navigation
 * to the cart and the burger menu (logout).</p>
 */
public class InventoryPage {

    private final WebDriver driver;

    // ── Locators ───────────────────────────────────────────────────────────────

    private static final By PAGE_TITLE        = By.cssSelector(".title");
    private static final By INVENTORY_LIST    = By.cssSelector(".inventory_list");
    private static final By ITEM_NAMES        = By.cssSelector(".inventory_item_name");
    private static final By CART_BADGE        = By.cssSelector(".shopping_cart_badge");
    private static final By CART_LINK         = By.cssSelector(".shopping_cart_link");
    private static final By BURGER_MENU       = By.id("react-burger-menu-btn");
    private static final By LOGOUT_LINK       = By.id("logout_sidebar_link");
    private static final By MENU_CLOSE        = By.id("react-burger-cross-btn");

    /** Dynamic locator: "Add to cart" button for a specific product by its data-test attribute. */
    private static By addToCartBtn(String productId) {
        return By.cssSelector("[data-test='add-to-cart-" + productId + "']");
    }

    /** Dynamic locator: "Remove" button for a specific product. */
    private static By removeBtn(String productId) {
        return By.cssSelector("[data-test='remove-" + productId + "']");
    }

    public InventoryPage(WebDriver driver) {
        this.driver = driver;
    }

    // ── Actions ────────────────────────────────────────────────────────────────

    /**
     * Adds a product to the cart by its SauceDemo product ID slug.
     *
     * <p>Product ID slugs: {@code sauce-labs-backpack}, {@code sauce-labs-bike-light},
     * {@code sauce-labs-bolt-t-shirt}, {@code sauce-labs-fleece-jacket},
     * {@code sauce-labs-onesie}, {@code test.allthethings()-t-shirt-(red)}</p>
     *
     * @param productId the product slug used in the data-test attribute
     * @return this page (fluent)
     */
    public InventoryPage addToCart(String productId) {
        WaitUtils.waitForClickability(driver, addToCartBtn(productId)).click();
        return this;
    }

    /**
     * Removes a product from the cart while on the inventory page.
     *
     * @param productId the product slug
     * @return this page (fluent)
     */
    public InventoryPage removeFromCart(String productId) {
        WaitUtils.waitForClickability(driver, removeBtn(productId)).click();
        return this;
    }

    /**
     * Navigates to the shopping cart page.
     *
     * @return a new {@link CartPage}
     */
    public CartPage goToCart() {
        WaitUtils.waitForClickability(driver, CART_LINK).click();
        return new CartPage(driver);
    }

    /**
     * Opens the burger menu and clicks Logout, returning to the login page.
     *
     * @return a new {@link LoginPage}
     */
    public LoginPage logout() {
        WaitUtils.waitForClickability(driver, BURGER_MENU).click();
        WaitUtils.waitForClickability(driver, LOGOUT_LINK).click();
        return new LoginPage(driver);
    }

    // ── Queries ────────────────────────────────────────────────────────────────

    /**
     * Returns the page title text (e.g. {@code "Products"}).
     *
     * @return title string
     */
    public String getPageTitle() {
        return WaitUtils.waitForVisibility(driver, PAGE_TITLE).getText();
    }

    /**
     * Returns {@code true} if the inventory list container is visible.
     *
     * @return {@code true} if on the inventory page
     */
    public boolean isOnInventoryPage() {
        try {
            return WaitUtils.waitForVisibility(driver, INVENTORY_LIST).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns the number shown on the cart badge, or {@code 0} if the badge is absent.
     *
     * @return cart item count
     */
    public int getCartBadgeCount() {
        try {
            String text = WaitUtils.waitForVisibility(driver, CART_BADGE).getText();
            return Integer.parseInt(text.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Returns the names of all products currently listed on the inventory page.
     *
     * @return list of product name strings
     */
    public List<String> getProductNames() {
        List<WebElement> elements = WaitUtils.waitForPresenceOfAll(driver, ITEM_NAMES);
        return elements.stream().map(WebElement::getText).toList();
    }

    /**
     * Returns {@code true} if the "Remove" button is visible for the given product,
     * indicating it is currently in the cart.
     *
     * @param productId the product slug
     * @return {@code true} if the product is in the cart
     */
    public boolean isInCart(String productId) {
        try {
            return WaitUtils.waitForPresence(driver, removeBtn(productId)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
