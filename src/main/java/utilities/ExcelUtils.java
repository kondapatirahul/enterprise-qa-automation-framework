package utilities;

import exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Excel test data reader backed by Apache POI.
 *
 * <p>Reads {@code .xlsx} workbooks and exposes data as
 * {@code List<Map<String, String>>} where each map represents one data row
 * with column headers as keys. This shape integrates directly with TestNG
 * {@code @DataProvider} methods.</p>
 *
 * <p>Supports reading from the file system or the classpath.
 * All workbook resources are closed after reading.</p>
 *
 * <p>This class must never be instantiated.</p>
 */
public final class ExcelUtils {

    private static final Logger log = LogManager.getLogger(ExcelUtils.class);

    private ExcelUtils() {}

    // ── Public API ─────────────────────────────────────────────────────────────

    /**
     * Reads all data rows from the specified sheet in an Excel file.
     *
     * <p>The first row is treated as the header row. Each subsequent row is
     * returned as a {@link Map} of {@code header -> cell value}. Empty rows
     * are skipped.</p>
     *
     * @param filePath  path to the {@code .xlsx} file (file system or classpath)
     * @param sheetName the name of the worksheet to read
     * @return an ordered list of row maps; never {@code null}, may be empty
     * @throws FrameworkException if the file cannot be opened or the sheet is not found
     */
    public static List<Map<String, String>> readSheet(String filePath, String sheetName) {
        log.debug("Reading Excel sheet '{}' from: {}", sheetName, filePath);
        try (Workbook workbook = openWorkbook(filePath)) {
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new FrameworkException(
                        "Sheet '" + sheetName + "' not found in: " + filePath);
            }
            List<Map<String, String>> data = parseSheet(sheet);
            log.info("Read {} data rows from sheet '{}' in: {}", data.size(), sheetName, filePath);
            return data;
        } catch (FrameworkException e) {
            throw e;
        } catch (IOException e) {
            throw new FrameworkException("Failed to read Excel file: " + filePath, e);
        }
    }

    /**
     * Reads all data rows from a sheet identified by its zero-based index.
     *
     * @param filePath   path to the {@code .xlsx} file
     * @param sheetIndex zero-based sheet index
     * @return an ordered list of row maps
     * @throws FrameworkException if the file cannot be opened or the index is out of range
     */
    public static List<Map<String, String>> readSheet(String filePath, int sheetIndex) {
        log.debug("Reading Excel sheet index {} from: {}", sheetIndex, filePath);
        try (Workbook workbook = openWorkbook(filePath)) {
            if (sheetIndex < 0 || sheetIndex >= workbook.getNumberOfSheets()) {
                throw new FrameworkException(
                        "Sheet index " + sheetIndex + " is out of range in: " + filePath);
            }
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            List<Map<String, String>> data = parseSheet(sheet);
            log.info("Read {} data rows from sheet index {} in: {}", data.size(), sheetIndex, filePath);
            return data;
        } catch (FrameworkException e) {
            throw e;
        } catch (IOException e) {
            throw new FrameworkException("Failed to read Excel file: " + filePath, e);
        }
    }

    /**
     * Reads a single row by its one-based row number from the specified sheet.
     *
     * <p>Row 1 is the header row; data starts at row 2.</p>
     *
     * @param filePath  path to the {@code .xlsx} file
     * @param sheetName the worksheet name
     * @param rowNumber one-based row number (2 = first data row)
     * @return a map of {@code header -> cell value} for the requested row
     * @throws FrameworkException if the row does not exist or the file cannot be read
     */
    public static Map<String, String> readRow(String filePath, String sheetName, int rowNumber) {
        List<Map<String, String>> allRows = readSheet(filePath, sheetName);
        int dataIndex = rowNumber - 2; // row 2 = index 0
        if (dataIndex < 0 || dataIndex >= allRows.size()) {
            throw new FrameworkException(
                    "Row " + rowNumber + " does not exist in sheet '" + sheetName + "'");
        }
        return allRows.get(dataIndex);
    }

    /**
     * Reads all values from a single column identified by its header name.
     *
     * @param filePath   path to the {@code .xlsx} file
     * @param sheetName  the worksheet name
     * @param columnName the header name of the column to extract
     * @return an ordered list of cell values for the column; never {@code null}
     * @throws FrameworkException if the column header is not found
     */
    public static List<String> readColumn(String filePath, String sheetName, String columnName) {
        List<Map<String, String>> allRows = readSheet(filePath, sheetName);
        if (allRows.isEmpty()) {
            return new ArrayList<>();
        }
        if (!allRows.get(0).containsKey(columnName)) {
            throw new FrameworkException(
                    "Column '" + columnName + "' not found in sheet '" + sheetName + "'");
        }
        List<String> column = new ArrayList<>(allRows.size());
        for (Map<String, String> row : allRows) {
            column.add(row.getOrDefault(columnName, ""));
        }
        log.debug("Read {} values from column '{}' in sheet '{}'", column.size(), columnName, sheetName);
        return column;
    }

    // ── Internal helpers ───────────────────────────────────────────────────────

    /**
     * Opens an {@link XSSFWorkbook} from the file system or classpath.
     *
     * @param filePath path to the {@code .xlsx} file
     * @return an open {@link Workbook}; caller is responsible for closing it
     * @throws IOException        if the file cannot be read
     * @throws FrameworkException if the file is not found on either source
     */
    private static Workbook openWorkbook(String filePath) throws IOException {
        if (Files.exists(Paths.get(filePath))) {
            return new XSSFWorkbook(Files.newInputStream(Paths.get(filePath)));
        }
        InputStream classpathStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(filePath);
        if (classpathStream == null) {
            throw new FrameworkException("Excel file not found: " + filePath);
        }
        return new XSSFWorkbook(classpathStream);
    }

    /**
     * Parses a {@link Sheet} into a list of header-keyed row maps.
     *
     * <p>Row 0 is the header row. Rows where all cells are blank are skipped.</p>
     *
     * @param sheet the POI {@link Sheet} to parse
     * @return list of row data maps
     */
    private static List<Map<String, String>> parseSheet(Sheet sheet) {
        List<Map<String, String>> data = new ArrayList<>();
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) return data;

        List<String> headers = extractHeaders(headerRow);

        for (int r = 1; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null || isRowEmpty(row)) continue;

            Map<String, String> rowMap = new LinkedHashMap<>();
            for (int c = 0; c < headers.size(); c++) {
                Cell cell = row.getCell(c, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                rowMap.put(headers.get(c), getCellValue(cell));
            }
            data.add(rowMap);
        }
        return data;
    }

    /**
     * Extracts header names from the first row of a sheet.
     *
     * @param headerRow the first {@link Row}
     * @return ordered list of header strings
     */
    private static List<String> extractHeaders(Row headerRow) {
        List<String> headers = new ArrayList<>();
        for (Cell cell : headerRow) {
            headers.add(getCellValue(cell).trim());
        }
        return headers;
    }

    /**
     * Converts a {@link Cell} value to a {@link String} regardless of its type.
     *
     * @param cell the cell to read
     * @return string representation of the cell value; empty string for blank cells
     */
    private static String getCellValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell)
                    ? cell.getLocalDateTimeCellValue().toLocalDate().toString()
                    : formatNumeric(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCachedFormulaResultType() == CellType.NUMERIC
                    ? formatNumeric(cell.getNumericCellValue())
                    : cell.getStringCellValue().trim();
            default      -> "";
        };
    }

    /**
     * Formats a numeric cell value, stripping the trailing {@code .0} for whole numbers.
     *
     * @param value the numeric value
     * @return formatted string
     */
    private static String formatNumeric(double value) {
        return (value == Math.floor(value) && !Double.isInfinite(value))
                ? String.valueOf((long) value)
                : String.valueOf(value);
    }

    /**
     * Returns {@code true} if every cell in the row is blank.
     *
     * @param row the row to check
     * @return {@code true} if the row is effectively empty
     */
    private static boolean isRowEmpty(Row row) {
        for (Cell cell : row) {
            if (cell.getCellType() != CellType.BLANK && !getCellValue(cell).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
