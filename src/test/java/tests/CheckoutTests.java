package tests;

import base.BaseTest;
import dataproviders.CheckoutDataProvider;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CheckoutPage;
import pages.InventoryPage;
import pages.LoginPage;

/**
 * Checkout test suite for SauceDemo.
 *
 * <h2>Data Source</h2>
 * <p>All credentials, product IDs, and customer info are read from the
 * {@code CheckoutTests} sheet in {@code testdata.xlsx} via
 * {@link CheckoutDataProvider}. Zero hardcoded values exist in this class.</p>
 *
 * <h2>Coverage</h2>
 * <ul>
 *   <li>Successful checkout — full happy path for each data row</li>
 *   <li>Validation errors — each blank-field row shows the correct error</li>
 * </ul>
 */
@Feature("Checkout")
public class CheckoutTests extends BaseTest {

    private static final String STEP_ONE_TITLE  = "Checkout: Your Information";
    private static final String STEP_TWO_TITLE  = "Checkout: Overview";
    private static final String COMPLETE_TITLE  = "Checkout: Complete!";
    private static final String PRODUCTS_TITLE  = "Products";

    // ── Shared helper ──────────────────────────────────────────────────────────

    /**
     * Logs in, adds the given product to the cart, and returns the {@link CartPage}.
     * Eliminates the login + add-to-cart duplication across every test method.
     */
    private CartPage loginAddProductAndGoToCart(String username, String password, String productId) {
        InventoryPage inventoryPage = new LoginPage(getDriver()).loginAs(username, password);
        inventoryPage.addToCart(productId);
        return inventoryPage.goToCart();
    }

    // ── Success path ───────────────────────────────────────────────────────────

    /**
     * Verifies the full checkout flow for each success row in {@code testdata.xlsx}.
     */
    @Test(groups = { "smoke", "regression" },
          dataProvider = "checkoutSuccessFromExcel",
          dataProviderClass = CheckoutDataProvider.class,
          description = "Full checkout flow completes with order confirmation for each Excel row")
    @Story("Checkout Success")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Data-driven (Excel): each success row should complete checkout and show confirmation.")
    public void successfulCheckoutFromExcel(String username, String password, String productId,
                                            String firstName, String lastName,
                                            String postalCode, String expectedResult) {
        logStep("Login as '" + username + "', add product '" + productId + "' [source: testdata.xlsx]");
        CartPage cartPage = loginAddProductAndGoToCart(username, password, productId);

        logStep("Proceed to checkout");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        logStep("Assert step one title");
        Assert.assertEquals(checkoutPage.getPageTitle(), STEP_ONE_TITLE,
                "Should be on checkout step one");

        logStep("Enter customer info: " + firstName + " " + lastName + ", " + postalCode);
        checkoutPage.enterCustomerInfo(firstName, lastName, postalCode);
        checkoutPage.clickContinue();

        logStep("Assert step two title");
        Assert.assertEquals(checkoutPage.getPageTitle(), STEP_TWO_TITLE,
                "Should be on checkout overview");

        logStep("Assert overview has 1 item and total is present");
        Assert.assertEquals(checkoutPage.getOverviewItemCount(), 1,
                "Overview should list 1 item");
        Assert.assertFalse(checkoutPage.getOrderTotal().isBlank(),
                "Order total should not be blank");

        logStep("Click Finish");
        checkoutPage.clickFinish();

        logStep("Assert confirmation: '" + expectedResult + "'");
        Assert.assertTrue(checkoutPage.isOrderConfirmed(),
                "Order confirmation header should be visible");
        Assert.assertTrue(checkoutPage.getConfirmationHeader().contains(expectedResult),
                "Confirmation header should contain '" + expectedResult
                + "' but was: '" + checkoutPage.getConfirmationHeader() + "'");

        logStep("Assert complete page title");
        Assert.assertEquals(checkoutPage.getPageTitle(), COMPLETE_TITLE,
                "Page title should be 'Checkout: Complete!'");
    }

    // ── Validation path ────────────────────────────────────────────────────────

    /**
     * Verifies that each validation row in {@code testdata.xlsx} shows the correct error.
     */
    @Test(groups = { "regression" },
          dataProvider = "checkoutValidationFromExcel",
          dataProviderClass = CheckoutDataProvider.class,
          description = "Each validation row from testdata.xlsx shows the correct step-one error")
    @Story("Checkout Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Data-driven (Excel): each blank-field row should show the matching required-field error.")
    public void checkoutValidationFromExcel(String username, String password, String productId,
                                            String firstName, String lastName,
                                            String postalCode, String expectedError) {
        logStep("Login as '" + username + "', add product '" + productId + "' [source: testdata.xlsx]");
        CartPage cartPage = loginAddProductAndGoToCart(username, password, productId);

        logStep("Proceed to checkout step one");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        logStep("Submit with: firstName='" + firstName + "', lastName='" + lastName
                + "', postalCode='" + postalCode + "'");
        checkoutPage.enterCustomerInfo(firstName, lastName, postalCode);
        checkoutPage.clickContinue();

        logStep("Assert validation error is displayed");
        Assert.assertTrue(checkoutPage.isStepOneErrorDisplayed(),
                "Validation error should be displayed for: firstName='" + firstName
                + "', lastName='" + lastName + "', postalCode='" + postalCode + "'");

        logStep("Assert error contains: '" + expectedError + "'");
        Assert.assertTrue(checkoutPage.getStepOneError().contains(expectedError),
                "Error should contain '" + expectedError
                + "' but was: '" + checkoutPage.getStepOneError() + "'");
    }

    // ── Cancel checkout ────────────────────────────────────────────────────────

    /**
     * Verifies that cancelling from step two returns to the inventory page.
     * Uses the first success row from Excel for credentials and product.
     */
    @Test(groups = { "regression" },
          dataProvider = "checkoutSuccessFromExcel",
          dataProviderClass = CheckoutDataProvider.class,
          description = "Cancelling checkout from step two returns to the inventory page")
    @Story("Checkout Success")
    @Severity(SeverityLevel.NORMAL)
    @Description("Data-driven (Excel): proceed to step two, cancel, assert Products page is shown.")
    public void cancelCheckoutReturnsToInventory(String username, String password, String productId,
                                                  String firstName, String lastName,
                                                  String postalCode, String expectedResult) {
        logStep("Login as '" + username + "', add product '" + productId + "'");
        CartPage cartPage = loginAddProductAndGoToCart(username, password, productId);

        logStep("Proceed to checkout and fill in customer info");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        checkoutPage.enterCustomerInfo(firstName, lastName, postalCode);
        checkoutPage.clickContinue();

        logStep("Assert we are on step two");
        Assert.assertEquals(checkoutPage.getPageTitle(), STEP_TWO_TITLE,
                "Should be on checkout step two before cancelling");

        logStep("Click Cancel");
        InventoryPage inventoryPage = checkoutPage.cancelCheckout();

        logStep("Assert Products page is displayed");
        Assert.assertTrue(inventoryPage.isOnInventoryPage(),
                "Should be back on inventory page after cancelling checkout");
        Assert.assertEquals(inventoryPage.getPageTitle(), PRODUCTS_TITLE,
                "Page title should be 'Products' after cancelling");
    }
}
