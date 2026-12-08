
package page.merchantPage;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;

import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import helpers.jaskdjaiurqasdasjdaksjaskdjaiurqasdasjdaks;

import java.net.URI;
import java.util.*;

public class checkMenuURLPage {

    private static final String SPREADSHEET_ID =
            "1cA4rgJEkuvpAYWVLD2IKyyp15UkL4VZ-MUbdnj22dp4";

    private static final String SHEET_NAME =
            "URL_Checking";

    public static void main(String[] args) throws Exception {

        checkMenuURLs();

    }

    public static void checkMenuURLs() throws Exception {

        System.out.println("Starting URL Checking Automation...");

        // 1. Connect to Google Sheets
        Sheets sheetsService =
                jaskdjaiurqasdasjdaksjaskdjaiurqasdasjdaks.getSheetsService();

        System.out.println("Google Sheets Connected!");

        // 2. Read Google Sheet data
        String readRange =
                "'" + SHEET_NAME + "'!A2:C";

        ValueRange response = sheetsService.spreadsheets()
                .values()
                .get(SPREADSHEET_ID, readRange)
                .execute();

        List<List<Object>> rows = response.getValues();

        if (rows == null || rows.isEmpty()) {
            System.out.println("No test data found!");
            return;
        }

        int passed = 0;
        int failed = 0;

        // 3. Start Playwright
        try (Playwright playwright = Playwright.create()) {

            Browser browser = playwright.chromium()
                    .launch(
                            new BrowserType.LaunchOptions()
                                    .setHeadless(false)
                    );

            Page page = browser.newPage();

            // 4. Loop through Google Sheet rows
            for (int i = 0; i < rows.size(); i++) {

                List<Object> row = rows.get(i);

                int excelRow = i + 2;

                String baseUrl = getValue(row, 0);
                String expectedEndpoint = getValue(row, 1);
                String expectedHeader = getValue(row, 2);

                // Stop at first empty Base URL
                if (baseUrl.isEmpty()) {

                    System.out.println(
                            "Empty row found: " + excelRow +
                                    ". Stopping execution."
                    );

                    break;
                }

                String actualUrl = "";
                String actualHeader = "";

                String endpointStatus = "FAIL";
                String headerStatus = "FAIL";
                String overallStatus = "FAIL";
                String httpStatus = "N/A";

                System.out.println("\nTesting row: " + excelRow);

                try {

                    // 5. Build complete URL
                    String completeUrl =
                            baseUrl.replaceAll("/+$", "") +
                                    "/" +
                                    expectedEndpoint.replaceAll("^/+", "");

                    // 6. Navigate to endpoint
                    Response navigationResponse =
                            page.navigate(completeUrl);

                    page.waitForLoadState(
                            LoadState.DOMCONTENTLOADED
                    );

                    // 7. Actual URL
                    actualUrl = page.url();

                    URI expectedURI = new URI(completeUrl);
                    URI actualURI = new URI(actualUrl);

                    // 8. Endpoint validation
                    String expectedPath = expectedURI.getPath();
                    String actualPath = actualURI.getPath();

                    if (expectedPath.equals(actualPath)) {
                        endpointStatus = "PASS";
                    }

                    // 9. HTTP status validation
                    boolean httpPassed = false;

                    if (navigationResponse != null) {

                        int status = navigationResponse.status();

                        httpStatus = String.valueOf(status);

                        httpPassed = status >= 200 && status < 300;
                    }

                    // 10. Get actual page header
                    Locator header = page.locator("h1").first();

                    if (header.count() > 0) {
                        actualHeader = header.innerText().trim();
                    }

                    // 11. Header validation
                    if (actualHeader.equalsIgnoreCase(
                            expectedHeader.trim())) {

                        headerStatus = "PASS";
                    }

                    // 12. Overall result
                    if (endpointStatus.equals("PASS") &&
                            headerStatus.equals("PASS") &&
                            httpPassed) {

                        overallStatus = "PASS";
                    }

                } catch (Exception e) {

                    System.out.println(
                            "Row " + excelRow +
                                    " error: " + e.getMessage()
                    );

                    try {
                        actualUrl = page.url();
                    } catch (Exception ignored) {
                        actualUrl = "Navigation Failed";
                    }
                }

                // 13. Prepare Google Sheet results
                List<Object> resultValues = Arrays.asList(
                        actualUrl,
                        actualHeader,
                        endpointStatus,
                        headerStatus,
                        overallStatus,
                        httpStatus
                );

                ValueRange updateBody = new ValueRange()
                        .setValues(
                                Collections.singletonList(resultValues)
                        );

                // Update columns D to I
                String updateRange =
                        "'" + SHEET_NAME + "'!D" +
                                excelRow + ":I" + excelRow;

                sheetsService.spreadsheets()
                        .values()
                        .update(
                                SPREADSHEET_ID,
                                updateRange,
                                updateBody
                        )
                        .setValueInputOption("RAW")
                        .execute();

                // 14. Print results
                System.out.println("Actual URL: " + actualUrl);
                System.out.println("Actual Header: " + actualHeader);
                System.out.println("Endpoint: " + endpointStatus);
                System.out.println("Header: " + headerStatus);
                System.out.println("HTTP: " + httpStatus);
                System.out.println("Overall: " + overallStatus);

                if (overallStatus.equals("PASS")) {
                    passed++;
                } else {
                    failed++;
                }

                System.out.println("Google Sheet Updated!");
            }

            browser.close();
        }

        System.out.println("\n========== EXECUTION SUMMARY ==========");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));
        System.out.println("URL Checking Completed!");
    }

    // Read Google Sheet cell safely
    private static String getValue(
            List<Object> row, int column) {

        if (row == null ||
                row.size() <= column ||
                row.get(column) == null) {

            return "";
        }

        return row.get(column).toString().trim();
    }
}
