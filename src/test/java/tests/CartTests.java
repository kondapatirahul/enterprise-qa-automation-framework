package tests;

import base.BaseTest;
import dataproviders.CartDataProvider;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.InventoryPage;
import pages.LoginPage;

/**
 * Shopping cart test suite for SauceDemo.
 *
 * <h2>Data Source</h2>
 * <p>All credentials and product data are read from the {@code CartTests} sheet
 * in {@code testdata.xlsx} via {@link CartDataProvider}. Zero hardcoded values
 * exist in this class.</p>
 *
 * <h2>Coverage</h2>
 * <ul>
 *   <li>Add each product — cart badge increments to 1</li>
 *   <li>Added product appears in cart with correct name</li>
 *   <li>Remove product from inventory page — badge returns to 0</li>
 *   <li>Remove product from cart page — cart becomes empty</li>
 * </ul>
 */
@Feature("Shopping Cart")
public class CartTests extends BaseTest {

    private static final String CART_TITLE = "Your Cart";

    // ── Shared helper ──────────────────────────────────────────────────────────

    /**
     * Logs in with the given credentials and returns the {@link InventoryPage}.
     */
    private InventoryPage loginAndGetInventory(String username, String password) {
        return new LoginPage(getDriver()).loginAs(username, password);
    }

    // ── Tests ──────────────────────────────────────────────────────────────────

    /**
     * Verifies that adding each product from Excel increments the cart badge to 1.
     */
    @Test(groups = { "smoke", "regression" },
          dataProvider = "cartProductsFromExcel",
          dataProviderClass = CartDataProvider.class,
          description = "Adding each product from testdata.xlsx increments the cart badge to 1")
    @Story("Add Item")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Data-driven (Excel): add each product and assert the cart badge shows 1.")
    public void addItemUpdatesBadge(String username, String password,
                                    String productId, String productName) {
        logStep("Login as '" + username + "' [source: testdata.xlsx / CartTests]");
        InventoryPage inventoryPage = loginAndGetInventory(username, password);

        logStep("Add product to cart: " + productName + " (id=" + productId + ")");
        inventoryPage.addToCart(productId);

        logStep("Assert cart badge count is 1");
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 1,
                "Cart badge should show 1 after adding: " + productName);
    }

    /**
     * Verifies that each product from Excel appears in the cart with the correct name.
     */
    @Test(groups = { "smoke", "regression" },
          dataProvider = "cartProductsFromExcel",
          dataProviderClass = CartDataProvider.class,
          description = "Each product from testdata.xlsx appears in the cart with the correct name")
    @Story("Add Item")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Data-driven (Excel): add each product, navigate to cart, assert name is listed.")
    public void addedItemAppearsInCart(String username, String password,
                                       String productId, String productName) {
        logStep("Login as '" + username + "'");
        InventoryPage inventoryPage = loginAndGetInventory(username, password);

        logStep("Add product: " + productName);
        inventoryPage.addToCart(productId);

        logStep("Navigate to cart page");
        CartPage cartPage = inventoryPage.goToCart();

        logStep("Assert cart page title is 'Your Cart'");
        Assert.assertEquals(cartPage.getPageTitle(), CART_TITLE,
                "Cart page title should be 'Your Cart'");

        logStep("Assert '" + productName + "' is listed in the cart");
        Assert.assertTrue(cartPage.containsItem(productName),
                "Cart should contain '" + productName + "'");

        logStep("Assert cart item count is 1");
        Assert.assertEquals(cartPage.getCartItemCount(), 1,
                "Cart should have exactly 1 item after adding: " + productName);
    }

    /**
     * Verifies that removing each product from the inventory page resets the badge to 0.
     */
    @Test(groups = { "regression" },
          dataProvider = "cartProductsFromExcel",
          dataProviderClass = CartDataProvider.class,
          description = "Removing each product from the inventory page resets the cart badge to 0")
    @Story("Remove Item")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Data-driven (Excel): add then remove each product from inventory; assert badge is 0.")
    public void removeItemFromInventoryPage(String username, String password,
                                            String productId, String productName) {
        logStep("Login as '" + username + "'");
        InventoryPage inventoryPage = loginAndGetInventory(username, password);

        logStep("Add product: " + productName);
        inventoryPage.addToCart(productId);

        logStep("Assert badge shows 1 before removal");
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 1,
                "Badge should be 1 before removing: " + productName);

        logStep("Remove product from inventory page: " + productName);
        inventoryPage.removeFromCart(productId);

        logStep("Assert cart badge is 0 after removal");
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 0,
                "Cart badge should be 0 after removing: " + productName);

        logStep("Assert product is no longer marked as in-cart");
        Assert.assertFalse(inventoryPage.isInCart(productId),
                "'" + productName + "' should not be in cart after removal");
    }

    /**
     * Verifies that removing each product from the cart page empties the cart.
     */
    @Test(groups = { "smoke", "regression" },
          dataProvider = "cartProductsFromExcel",
          dataProviderClass = CartDataProvider.class,
          description = "Removing each product from the cart page empties the cart")
    @Story("Remove Item")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Data-driven (Excel): add each product, go to cart, remove it, assert cart is empty.")
    public void removeItemFromCartPage(String username, String password,
                                       String productId, String productName) {
        logStep("Login as '" + username + "'");
        InventoryPage inventoryPage = loginAndGetInventory(username, password);

        logStep("Add product: " + productName);
        inventoryPage.addToCart(productId);

        logStep("Navigate to cart page");
        CartPage cartPage = inventoryPage.goToCart();

        logStep("Assert '" + productName + "' is in cart before removal");
        Assert.assertTrue(cartPage.containsItem(productName),
                "'" + productName + "' should be in cart before removal");

        logStep("Remove '" + productName + "' from cart page");
        cartPage.removeItem(productId);

        logStep("Assert cart is empty after removal");
        Assert.assertTrue(cartPage.isCartEmpty(),
                "Cart should be empty after removing: " + productName);
    }
}
