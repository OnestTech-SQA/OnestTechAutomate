package page;

import helpers.jaskdjaiurqasdasjdaksjaskdjaiurqasdasjdaks;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static helpers.download.fileId;
import static utils.constant.Resource_folder_path;
import static utils.constant.locatorsPageName;

public class getLocators {

    private static final String EXCEL_FILE_PATH = Resource_folder_path;

    private static final String DEFAULT_SHEET_NAME = locatorsPageName;

    private static XSSFWorkbook excelWorkbook;
    private static XSSFSheet excelWSheet;

    private static final DataFormatter formatter = new DataFormatter();

    // Guard: the Google Sheet is downloaded only once per test run
    private static boolean downloadedThisRun = false;

    public getLocators() {
    }

    // =========================================================
    // DOWNLOAD (call ONCE from @BeforeSuite in BaseTest)
    // =========================================================

    /**
     * Downloads the latest Google Sheet, replaces local locators.xlsx, loads it. Once per run.
     */
    public static synchronized void downloadFreshSheet()
            throws IOException, GeneralSecurityException {

        if (downloadedThisRun) {
            System.out.println("⏭ Sheet already downloaded in this run. Skipping.");
            return;
        }

        refreshGoogleSheet();
        downloadedThisRun = true;   // set only after full success
    }

    /**
     * Forces a download now (ignores the once-per-run guard).
     */
    public static synchronized void refreshGoogleSheet()
            throws IOException, GeneralSecurityException {

        closeWorkbook();

        jaskdjaiurqasdasjdaksjaskdjaiurqasdasjdaks.getSheet(
                fileId,
                EXCEL_FILE_PATH,
                DEFAULT_SHEET_NAME
        );

        loadWorkbook();   // already selects DEFAULT_SHEET_NAME

        System.out.println("Using: " + Paths.get(EXCEL_FILE_PATH).toAbsolutePath());
    }

    // =========================================================
    // LOAD LOCAL WORKBOOK (never downloads)
    // =========================================================

    public static void loadWorkbook() throws IOException {

        Path path = Paths.get(EXCEL_FILE_PATH);

        if (!Files.exists(path)) {
            throw new IOException("Excel file not found: " + path.toAbsolutePath());
        }

        closeWorkbook();

        try (FileInputStream inputStream = new FileInputStream(path.toFile())) {
            excelWorkbook = new XSSFWorkbook(inputStream);
        }

        setExcelFileSheet(DEFAULT_SHEET_NAME);
    }

    private static void ensureSheetLoaded() {
        if (excelWorkbook == null) {
            try {
                loadWorkbook();   // local file only, no download here
            } catch (IOException e) {
                throw new RuntimeException(
                        "locators.xlsx not found. The download step did not run.", e);
            }
        }
    }

    // =========================================================
    // SELECT TAB (ignores case and extra spaces)
    // =========================================================

    public static void setExcelFileSheet(String sheetName) {

        if (excelWorkbook == null) {
            throw new IllegalStateException("Excel workbook has not been loaded.");
        }

        String target = sheetName.trim().replaceAll("\\s+", " ");
        int sheetIndex = -1;
        StringBuilder names = new StringBuilder();

        for (int i = 0; i < excelWorkbook.getNumberOfSheets(); i++) {
            String actual = excelWorkbook.getSheetName(i);
            names.append("[").append(actual).append("] ");
            if (actual.trim().replaceAll("\\s+", " ").equalsIgnoreCase(target)) {
                sheetIndex = i;
            }
        }

        if (sheetIndex < 0) {
            throw new NoSuchElementException(
                    "Sheet '" + sheetName + "' not found. Available sheets: " + names);
        }

        excelWorkbook.setActiveSheet(sheetIndex);
        excelWorkbook.setSelectedTab(sheetIndex);
        excelWSheet = excelWorkbook.getSheetAt(sheetIndex);
    }

    // =========================================================
    // HEADER / ROW LOOKUPS
    // =========================================================

    private static int findColumnIndex(String columnName) {

        ensureSheetLoaded();

        Row headerRow = excelWSheet.getRow(0);

        if (headerRow == null) {
            return -1;
        }

        for (int i = 0; i < headerRow.getLastCellNum(); i++) {

            Cell cell = headerRow.getCell(i);

            if (cell == null) {
                continue;
            }

            String value = formatter.formatCellValue(cell).trim();

            if (value.equalsIgnoreCase(columnName.trim())) {
                return i;
            }
        }

        return -1;
    }

    // Find row using ProjectNameRole column; returns -1 if not found
    private static int findRowIndex(String projectRole) {

        ensureSheetLoaded();

        int roleColumn = findColumnIndex("ProjectNameRole");

        if (roleColumn == -1) {
            throw new NoSuchElementException(
                    "ProjectNameRole column header not found in " + DEFAULT_SHEET_NAME);
        }

        for (int i = 1; i <= excelWSheet.getLastRowNum(); i++) {

            Row row = excelWSheet.getRow(i);

            if (row == null) {
                continue;
            }

            Cell cell = row.getCell(roleColumn);

            if (cell == null) {
                continue;
            }

            String value = formatter.formatCellValue(cell).trim();

            if (value.equalsIgnoreCase(projectRole.trim())) {
                return i;
            }
        }

        return -1;
    }

    private static int findProjectRoleRow(String projectRole) {

        int rowIndex = findRowIndex(projectRole);

        if (rowIndex == -1) {
            throw new NoSuchElementException(
                    "ProjectNameRole '" + projectRole + "' not found in " + DEFAULT_SHEET_NAME);
        }

        return rowIndex;
    }

    // =========================================================
    // PUBLIC READ METHODS
    // =========================================================

    // MAIN METHOD: Find value by ProjectNameRole + column header
    public static String getLocator(String projectRole, String columnName) {

        ensureSheetLoaded();

        int rowIndex = findProjectRoleRow(projectRole);
        int columnIndex = findColumnIndex(columnName);

        if (columnIndex == -1) {
            throw new NoSuchElementException(
                    "Column header '" + columnName + "' not found in sheet '"
                            + DEFAULT_SHEET_NAME + "'");
        }

        Row row = excelWSheet.getRow(rowIndex);
        Cell cell = row.getCell(columnIndex);

        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }

    // Same as getLocator (kept for existing callers)
    public static String getProjectRoleValue(String projectRole, String columnName) {
        return getLocator(projectRole, columnName);
    }

    // Get every project role for TestNG
    public static List<String> getAllProjectRoles() {

        ensureSheetLoaded();

        List<String> roles = new ArrayList<>();

        int roleColumn = findColumnIndex("ProjectNameRole");

        if (roleColumn == -1) {
            throw new NoSuchElementException("ProjectNameRole header not found.");
        }

        for (int i = 1; i <= excelWSheet.getLastRowNum(); i++) {

            Row row = excelWSheet.getRow(i);

            if (row == null) {
                continue;
            }

            Cell cell = row.getCell(roleColumn);

            if (cell == null) {
                continue;
            }

            String role = formatter.formatCellValue(cell).trim();

            if (!role.isEmpty()) {
                roles.add(role);
            }
        }

        return roles;
    }

    // Get ProjectNameRole by Excel row number (row 1 = headers)
    public static String getProjectRoleByRow(int excelRowNumber) {

        ensureSheetLoaded();

        Row row = excelWSheet.getRow(excelRowNumber - 1);

        if (row == null) {
            throw new NoSuchElementException("Row " + excelRowNumber + " not found.");
        }

        int projectRoleColumn = findColumnIndex("ProjectNameRole");

        if (projectRoleColumn == -1) {
            throw new NoSuchElementException("ProjectNameRole column not found.");
        }

        Cell cell = row.getCell(projectRoleColumn);

        if (cell == null) {
            throw new NoSuchElementException(
                    "ProjectNameRole is empty in row " + excelRowNumber);
        }

        return formatter.formatCellValue(cell).trim();
    }

    // =========================================================
    // SAVE / CLOSE
    // =========================================================

    public static void saveWorkbook() throws IOException {

        if (excelWorkbook == null) {
            return;
        }

        try (FileOutputStream outputStream = new FileOutputStream(EXCEL_FILE_PATH)) {
            excelWorkbook.write(outputStream);
        }
    }

    public static void closeWorkbook() {

        if (excelWorkbook != null) {

            try {
                excelWorkbook.close();
            } catch (IOException e) {
                e.printStackTrace();
            }

            excelWorkbook = null;
            excelWSheet = null;
        }
    }
}