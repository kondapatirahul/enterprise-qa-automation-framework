package models;

/**
 * Represents one row of checkout customer information read from
 * the {@code CheckoutTests} sheet in {@code testdata.xlsx}.
 *
 * <p>Constructed directly from the {@code Map<String, String>} row
 * returned by {@link utilities.ExcelUtils#readSheet}.</p>
 */
public class CheckoutData {

    private final String testCaseId;
    private final String firstName;
    private final String lastName;
    private final String postalCode;
    private final String productId;
    private final String expectedResult;
    private final boolean execute;

    /**
     * Constructs a {@code CheckoutData} from raw Excel column values.
     *
     * @param testCaseId     unique test case identifier
     * @param firstName      customer first name
     * @param lastName       customer last name
     * @param postalCode     delivery postal code
     * @param productId      SauceDemo product slug to add to cart
     * @param expectedResult expected outcome description
     * @param execute        whether this row should be executed
     */
    public CheckoutData(String testCaseId, String firstName, String lastName,
                        String postalCode, String productId,
                        String expectedResult, boolean execute) {
        this.testCaseId     = testCaseId;
        this.firstName      = firstName;
        this.lastName       = lastName;
        this.postalCode     = postalCode;
        this.productId      = productId;
        this.expectedResult = expectedResult;
        this.execute        = execute;
    }

    public String getTestCaseId()     { return testCaseId; }
    public String getFirstName()      { return firstName; }
    public String getLastName()       { return lastName; }
    public String getPostalCode()     { return postalCode; }
    public String getProductId()      { return productId; }
    public String getExpectedResult() { return expectedResult; }
    public boolean isExecute()        { return execute; }

    @Override
    public String toString() {
        return "CheckoutData{id='" + testCaseId + "', name='" + firstName + " " + lastName
                + "', postal='" + postalCode + "', product='" + productId + "'}";
    }
}
