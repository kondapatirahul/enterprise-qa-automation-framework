package dataproviders;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.DataProvider;
import utilities.ExcelUtils;

import java.util.List;
import java.util.Map;

/**
 * TestNG {@link DataProvider} methods for checkout test scenarios.
 *
 * <h2>Data Source</h2>
 * <p>All data is read from the {@code CheckoutTests} sheet in {@code testdata.xlsx}
 * via {@link ExcelUtils}. Rows are split by whether the {@code FirstName},
 * {@code LastName}, and {@code PostalCode} fields are all populated (success path)
 * or at least one is blank (validation path).</p>
 *
 * <p>Zero hardcoded customer info, credentials, or product IDs exist in this class.</p>
 */
public class CheckoutDataProvider {

    private static final Logger log = LogManager.getLogger(CheckoutDataProvider.class);

    private static final String EXCEL_FILE      = "testdata.xlsx";
    private static final String CHECKOUT_SHEET  = "CheckoutTests";

    private static final String COL_USERNAME    = "Username";
    private static final String COL_PASSWORD    = "Password";
    private static final String COL_PRODUCT_ID  = "ProductId";
    private static final String COL_FIRST_NAME  = "FirstName";
    private static final String COL_LAST_NAME   = "LastName";
    private static final String COL_POSTAL_CODE = "PostalCode";
    private static final String COL_EXPECTED    = "ExpectedResult";
    private static final String COL_EXECUTE     = "Execute";

    private CheckoutDataProvider() {}

    /**
     * Provides <b>successful</b> checkout rows — all customer info fields are populated.
     *
     * <p>Each row: {@code { username, password, productId, firstName, lastName, postalCode, expectedResult }}</p>
     *
     * @return 2-D array — one row per executable success scenario
     */
    @DataProvider(name = "checkoutSuccessFromExcel", parallel = true)
    public static Object[][] checkoutSuccessFromExcel() {
        List<Map<String, String>> rows = ExcelUtils.readSheet(EXCEL_FILE, CHECKOUT_SHEET);
        Object[][] data = rows.stream()
                .filter(r -> "Yes".equalsIgnoreCase(r.get(COL_EXECUTE)))
                .filter(CheckoutDataProvider::isComplete)
                .map(r -> new Object[]{
                        r.get(COL_USERNAME),
                        r.get(COL_PASSWORD),
                        r.get(COL_PRODUCT_ID),
                        r.get(COL_FIRST_NAME),
                        r.get(COL_LAST_NAME),
                        r.get(COL_POSTAL_CODE),
                        r.get(COL_EXPECTED)
                })
                .toArray(Object[][]::new);
        log.info("CheckoutDataProvider [checkoutSuccessFromExcel]: {} rows loaded", data.length);
        return data;
    }

    /**
     * Provides <b>validation</b> checkout rows — at least one customer info field is blank.
     *
     * <p>Each row: {@code { username, password, productId, firstName, lastName, postalCode, expectedErrorFragment }}</p>
     *
     * @return 2-D array — one row per executable validation scenario
     */
    @DataProvider(name = "checkoutValidationFromExcel", parallel = true)
    public static Object[][] checkoutValidationFromExcel() {
        List<Map<String, String>> rows = ExcelUtils.readSheet(EXCEL_FILE, CHECKOUT_SHEET);
        Object[][] data = rows.stream()
                .filter(r -> "Yes".equalsIgnoreCase(r.get(COL_EXECUTE)))
                .filter(r -> !isComplete(r))
                .map(r -> new Object[]{
                        r.get(COL_USERNAME),
                        r.get(COL_PASSWORD),
                        r.get(COL_PRODUCT_ID),
                        r.get(COL_FIRST_NAME),
                        r.get(COL_LAST_NAME),
                        r.get(COL_POSTAL_CODE),
                        r.get(COL_EXPECTED)
                })
                .toArray(Object[][]::new);
        log.info("CheckoutDataProvider [checkoutValidationFromExcel]: {} rows loaded", data.length);
        return data;
    }

    /**
     * Returns {@code true} if all three customer info fields are non-blank.
     *
     * @param row the Excel row map
     * @return {@code true} if the row represents a complete (success-path) checkout
     */
    private static boolean isComplete(Map<String, String> row) {
        return !row.getOrDefault(COL_FIRST_NAME,  "").isBlank()
            && !row.getOrDefault(COL_LAST_NAME,   "").isBlank()
            && !row.getOrDefault(COL_POSTAL_CODE, "").isBlank();
    }
}
