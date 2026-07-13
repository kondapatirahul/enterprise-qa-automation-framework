package dataproviders;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.DataProvider;
import utilities.ExcelUtils;

import java.util.List;
import java.util.Map;

/**
 * TestNG {@link DataProvider} methods for shopping cart test scenarios.
 *
 * <h2>Data Source</h2>
 * <p>All data is read from the {@code CartTests} sheet in {@code testdata.xlsx}
 * via {@link ExcelUtils}. Only rows where {@code Execute = Yes} are returned.</p>
 *
 * <p>Zero hardcoded product IDs, names, or credentials exist in this class.</p>
 */
public class CartDataProvider {

    private static final Logger log = LogManager.getLogger(CartDataProvider.class);

    private static final String EXCEL_FILE  = "testdata.xlsx";
    private static final String CART_SHEET  = "CartTests";

    private static final String COL_USERNAME     = "Username";
    private static final String COL_PASSWORD     = "Password";
    private static final String COL_PRODUCT_ID   = "ProductId";
    private static final String COL_PRODUCT_NAME = "ProductName";
    private static final String COL_EXECUTE      = "Execute";

    private CartDataProvider() {}

    /**
     * Provides one row per executable cart test case from {@code testdata.xlsx}.
     *
     * <p>Each row: {@code { username, password, productId, productName }}</p>
     *
     * <p>Used by add-to-cart and remove-from-cart tests to verify each product
     * can be independently added and removed.</p>
     *
     * @return 2-D array — one row per executable cart test case
     */
    @DataProvider(name = "cartProductsFromExcel", parallel = true)
    public static Object[][] cartProductsFromExcel() {
        List<Map<String, String>> rows = ExcelUtils.readSheet(EXCEL_FILE, CART_SHEET);
        Object[][] data = rows.stream()
                .filter(r -> "Yes".equalsIgnoreCase(r.get(COL_EXECUTE)))
                .map(r -> new Object[]{
                        r.get(COL_USERNAME),
                        r.get(COL_PASSWORD),
                        r.get(COL_PRODUCT_ID),
                        r.get(COL_PRODUCT_NAME)
                })
                .toArray(Object[][]::new);
        log.info("CartDataProvider [cartProductsFromExcel]: {} rows loaded", data.length);
        return data;
    }
}
