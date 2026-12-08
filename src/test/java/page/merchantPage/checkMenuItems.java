package page.merchantPage;

import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.microsoft.playwright.ConsoleMessage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.WaitUntilState;

import helpers.jaskdjaiurqasdasjdaksjaskdjaiurqasdasjdaks;
import org.testng.Assert;
import page.BasePage;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

public class checkMenuItems extends BasePage {

    private static final String SPREADSHEET_ID =
            "1cA4rgJEkuvpAYWVLD2IKyyp15UkL4VZ-MUbdnj22dp4";

    private static final String SHEET_NAME = "MenuItemChecker";

    private static final int TIMEOUT = 10000;

    public checkMenuItems(Page page) {
        super(page);
    }

    // MAIN METHOD
    public void checkMenuURLs() throws Exception {

        Sheets sheetsService =
                jaskdjaiurqasdasjdaksjaskdjaiurqasdasjdaks.getSheetsService();

        // Read Google Sheet columns A to F
        String readRange = "'" + SHEET_NAME + "'!A2:F";

        ValueRange response = sheetsService.spreadsheets()
                .values()
                .get(SPREADSHEET_ID, readRange)
                .execute();

        List<List<Object>> rows = response.getValues();

        if (rows == null || rows.isEmpty()) {
            System.out.println("No data found in Google Sheet.");
            return;
        }

        int rowNumber = 2;
        boolean stopExecution = false;
        String stopReason = "";

        // STEP 1: Get Menu Page URL from first data row
        String menuPageUrl = getCell(rows.get(0), 0);

        if (menuPageUrl.isEmpty()) {
            Assert.fail("Menu Page URL is empty in Google Sheet column A.");
        }

        // STEP 2: Navigate to Menu Page URL after login (skip navigate if already on target URL)
        System.out.println("\n========================================");
        System.out.println("OPENING MENU PAGE AFTER LOGIN");
        System.out.println("Menu Page URL: " + menuPageUrl);
        System.out.println("========================================");

        String targetUrl = menuPageUrl.trim();
        if (!page.url().equalsIgnoreCase(targetUrl)) {
            try {
                page.navigate(
                        targetUrl,
                        new Page.NavigateOptions()
                                .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
                                .setTimeout(TIMEOUT)
                );
            } catch (PlaywrightException pe) {
                System.err.println("Navigation note: " + pe.getMessage());
            }
        }
        page.waitForLoadState();
        page.waitForTimeout(1000);

        System.out.println("Current URL: " + page.url());

        // Check that navigation did not redirect to another origin
        if (!getOrigin(page.url()).equalsIgnoreCase(getOrigin(menuPageUrl))) {
            Assert.fail("Unable to open Menu Page URL after login. Current URL: " + page.url());
        }

        // STEP 3: Execute each spreadsheet row
        for (List<Object> row : rows) {

            String baseUrl = getCell(row, 0);
            String module = getCell(row, 1);
            String child1 = getCell(row, 2);
            String child2 = getCell(row, 3);
            String child3 = getCell(row, 4);
            String expectedEndpoint = getCell(row, 5);

            String actualUrl = "";
            String endpointStatus = "FAIL";
            String httpStatus = "N/A";
            String overallStatus = "FAIL";
            String errorMessage = "";

            AtomicReference<Integer> capturedHttpStatus =
                    new AtomicReference<>(null);
            AtomicReference<String> capturedHttpUrl =
                    new AtomicReference<>("");
            List<String> observedResponses = new ArrayList<>();
            List<String> consoleErrors = new ArrayList<>();

            Consumer<Response> responseHandler = null;
            Consumer<ConsoleMessage> consoleHandler = null;

            System.out.println("\n========================================");
            System.out.println("EXECUTING SHEET ROW: " + rowNumber);
            System.out.println("MODULE: " + module);
            System.out.println("EXPECTED ENDPOINT: " + expectedEndpoint);
            System.out.println("========================================");

            try {

                // STEP 4: Validate input
                if (baseUrl.isEmpty()
                        || module.isEmpty()
                        || expectedEndpoint.isEmpty()) {

                    Assert.fail("Menu Page URL, Module or Expected Endpoint is empty on Row " + rowNumber);
                }

                // All rows should use the same Menu Page URL
                if (!baseUrl.equalsIgnoreCase(menuPageUrl)) {
                    Assert.fail("Different Menu Page URL found in row "
                            + rowNumber + ". Expected: " + menuPageUrl
                            + " | Found: " + baseUrl);
                }

                // STEP 5: Verify browser is on Menu Page URL
                System.out.println("Current browser URL: " + page.url());

                String expectedOrigin = getOrigin(baseUrl);

                if (!getOrigin(page.url()).equalsIgnoreCase(expectedOrigin)) {
                    Assert.fail("Browser is not on the expected website. Expected: "
                            + baseUrl + " | Current: " + page.url());
                }

                String expectedPath = getExpectedPath(expectedEndpoint);
                System.out.println("Normalized Expected Path: " + expectedPath);

                // STEP 6: Attach response listener BEFORE clicking menu items
                responseHandler = res -> {
                    try {
                        URI responseURI = new URI(res.url());
                        String responsePath = normalizePath(responseURI.getRawPath());
                        String entry = res.status() + " " + responsePath;
                        observedResponses.add(entry);

                        if (responsePath.equalsIgnoreCase(expectedPath)) {
                            capturedHttpStatus.set(res.status());
                            capturedHttpUrl.set(res.url());
                            System.out.println("HTTP Response (matched expected path): "
                                    + res.status() + " | " + res.url());
                        } else if (res.status() >= 400 && capturedHttpStatus.get() == null) {
                            // Capture error response even if path differed (e.g., wrong/missing endpoint)
                            capturedHttpStatus.set(res.status());
                            capturedHttpUrl.set(res.url());
                            System.err.println("HTTP Error Response: "
                                    + res.status() + " | " + res.url());
                        }
                    } catch (Exception ignored) {
                    }
                };

                page.onResponse(responseHandler);

                // STEP 7: Attach console error listener BEFORE clicking menu items
                consoleHandler = message -> {
                    if ("error".equalsIgnoreCase(message.type())) {
                        String error = "Browser Console Error: " + message.text();
                        consoleErrors.add(error);
                        System.err.println(error);
                    }
                };

                page.onConsoleMessage(consoleHandler);

                // STEP 8: Click Module
                System.out.println("Clicking Module: " + module);
                if (!clickVisibleText(module)) {
                    Assert.fail("Module not found or could not be clicked: " + module);
                }
                page.waitForTimeout(500);

                // STEP 9: Click Child 1
                if (!child1.isEmpty()) {
                    System.out.println("Clicking Child 1: " + child1);
                    if (!clickVisibleText(child1)) {
                        Assert.fail("Child 1 not found or could not be clicked: " + child1);
                    }
                    page.waitForTimeout(500);
                }

                // STEP 10: Click Child 2
                if (!child2.isEmpty()) {
                    System.out.println("Clicking Child 2: " + child2);
                    if (!clickVisibleText(child2)) {
                        Assert.fail("Child 2 not found or could not be clicked: " + child2);
                    }
                    page.waitForTimeout(500);
                }

                // STEP 11: Click Child 3
                if (!child3.isEmpty()) {
                    System.out.println("Clicking Child 3: " + child3);
                    if (!clickVisibleText(child3)) {
                        Assert.fail("Child 3 not found or could not be clicked: " + child3);
                    }
                    page.waitForTimeout(500);
                }

                // STEP 12: Wait for navigation
                page.waitForTimeout(1500);

                // STEP 13: Get actual URL
                actualUrl = page.url();
                System.out.println("Actual URL: " + actualUrl);

                String actualOrigin = getOrigin(actualUrl);
                String actualPath = getPath(actualUrl);

                System.out.println("Expected Origin: " + expectedOrigin);
                System.out.println("Actual Origin: " + actualOrigin);
                System.out.println("Expected Path: " + expectedPath);
                System.out.println("Actual Path: " + actualPath);

                // STEP 14: Validate URL / Endpoint
                if (!expectedOrigin.equalsIgnoreCase(actualOrigin)
                        || !expectedPath.equalsIgnoreCase(actualPath)) {

                    endpointStatus = "FAIL";
                    overallStatus = "FAIL";
                    stopExecution = true;

                    errorMessage = "WRONG ENDPOINT / URL MISMATCH | "
                            + "Expected: " + expectedOrigin + expectedPath
                            + " | Actual: " + actualUrl;

                    if (!observedResponses.isEmpty()) {
                        errorMessage += " | Observed Responses: "
                                + String.join(", ", observedResponses);
                    }

                    printWarning(
                            rowNumber,
                            module,
                            expectedEndpoint,
                            actualUrl,
                            errorMessage
                    );

                } else {
                    endpointStatus = "PASS";
                }

                // STEP 15: Validate HTTP status
                Integer status = capturedHttpStatus.get();

                if (status != null) {
                    httpStatus = String.valueOf(status);

                    if (status < 200 || status >= 400) {
                        overallStatus = "FAIL";
                        stopExecution = true;

                        String httpErr = "HTTP ERROR | Status: " + status
                                + (capturedHttpUrl.get().isEmpty() ? "" : " (" + capturedHttpUrl.get() + ")");

                        errorMessage = errorMessage.isEmpty()
                                ? httpErr
                                : errorMessage + " | " + httpErr;

                        printWarning(
                                rowNumber,
                                module,
                                expectedEndpoint,
                                actualUrl,
                                httpErr
                        );
                    } else if (endpointStatus.equals("PASS")) {
                        overallStatus = "PASS";
                    }
                } else {
                    httpStatus = "N/A";
                    if (endpointStatus.equals("PASS")) {
                        overallStatus = "NOT VERIFIED";
                    }
                }

                // STEP 16: Add console errors
                if (!consoleErrors.isEmpty()) {
                    String consoleErrorText = String.join(" | ", consoleErrors);

                    errorMessage = errorMessage.isEmpty()
                            ? consoleErrorText
                            : errorMessage + " | " + consoleErrorText;

                    overallStatus = "FAIL";
                    stopExecution = true;

                    System.err.println("\nBROWSER CONSOLE ERRORS:");
                    for (String consoleError : consoleErrors) {
                        System.err.println(consoleError);
                    }

                    printWarning(
                            rowNumber,
                            module,
                            expectedEndpoint,
                            actualUrl,
                            consoleErrorText
                    );
                }

                if (stopExecution) {
                    stopReason = errorMessage;
                }

            } catch (AssertionError ae) {

                endpointStatus = "FAIL";
                overallStatus = "FAIL";
                stopExecution = true;
                errorMessage = "AssertionError: " + ae.getMessage();

                try {
                    actualUrl = page.url();
                } catch (Exception ignored) {
                    actualUrl = "N/A";
                }

                if (!consoleErrors.isEmpty()) {
                    errorMessage += " | " + String.join(" | ", consoleErrors);
                }

                stopReason = errorMessage;
                printWarning(rowNumber, module, expectedEndpoint, actualUrl, errorMessage);

            } catch (PlaywrightException pe) {

                endpointStatus = "FAIL";
                overallStatus = "FAIL";
                stopExecution = true;
                errorMessage = "PlaywrightException: " + pe.getMessage();

                try {
                    actualUrl = page.url();
                } catch (Exception ignored) {
                    actualUrl = "N/A";
                }

                if (!consoleErrors.isEmpty()) {
                    errorMessage += " | " + String.join(" | ", consoleErrors);
                }

                stopReason = errorMessage;
                printWarning(rowNumber, module, expectedEndpoint, actualUrl, errorMessage);

            } catch (Exception e) {

                endpointStatus = "FAIL";
                overallStatus = "FAIL";
                stopExecution = true;
                errorMessage = e.getClass().getSimpleName() + ": " + e.getMessage();

                try {
                    actualUrl = page.url();
                } catch (Exception ignored) {
                    actualUrl = "N/A";
                }

                System.err.println("\nCOMPLETE EXCEPTION DETAILS:");
                e.printStackTrace(System.err);

                if (!consoleErrors.isEmpty()) {
                    errorMessage += " | " + String.join(" | ", consoleErrors);
                }

                stopReason = errorMessage;
                printWarning(rowNumber, module, expectedEndpoint, actualUrl, errorMessage);

            } finally {

                if (responseHandler != null) {
                    try {
                        page.offResponse(responseHandler);
                    } catch (Exception e) {
                        System.err.println("Response listener removal failed: " + e.getMessage());
                    }
                }

                if (consoleHandler != null) {
                    try {
                        page.offConsoleMessage(consoleHandler);
                    } catch (Exception e) {
                        System.err.println("Console listener removal failed: " + e.getMessage());
                    }
                }
            }

            // STEP 17: Update Google Sheet columns G to K
            List<Object> resultValues = new ArrayList<>();
            resultValues.add(actualUrl);
            resultValues.add(endpointStatus);
            resultValues.add(httpStatus);
            resultValues.add(overallStatus);
            resultValues.add(errorMessage);

            updateGoogleSheet(sheetsService, rowNumber, resultValues);

            System.out.println("\n========================================");
            System.out.println("ROW: " + rowNumber);
            System.out.println("ENDPOINT STATUS: " + endpointStatus);
            System.out.println("HTTP STATUS: " + httpStatus);
            System.out.println("OVERALL STATUS: " + overallStatus);
            System.out.println("ERROR MESSAGE: " + errorMessage);
            System.out.println("========================================");

            // STEP 18: Stop execution on failure
            if (stopExecution) {

                String finalReason = stopReason.isEmpty() ? errorMessage : stopReason;

                System.err.println("\n");
                System.err.println("########################################");
                System.err.println("       TEST EXECUTION STOPPED!");
                System.err.println("########################################");
                System.err.println("Failed Row: " + rowNumber);
                System.err.println("Failed Module: " + module);
                System.err.println("Reason: " + finalReason);
                System.err.println("Google Sheet updated successfully.");
                System.err.println("Remaining rows will NOT execute.");
                System.err.println("########################################");

                Assert.fail("Test failed at Row " + rowNumber + " (" + module + "): " + finalReason);
            }

            // STEP 19: Return to Menu Page URL for next row
            try {
                System.out.println("Returning to Menu Page URL...");
                goToMenuPage(menuPageUrl);
                System.out.println("Menu Page ready: " + page.url());
            } catch (Exception e) {
                errorMessage = "Menu Page navigation failed: " + e.getMessage();
                printWarning(rowNumber, module, expectedEndpoint, actualUrl, errorMessage);

                List<Object> updatedValues = new ArrayList<>();
                updatedValues.add(actualUrl);
                updatedValues.add(endpointStatus);
                updatedValues.add(httpStatus);
                updatedValues.add("FAIL");
                updatedValues.add(errorMessage);

                updateGoogleSheet(sheetsService, rowNumber, updatedValues);
                Assert.fail("Menu Page navigation failed at Row " + rowNumber + ": " + e.getMessage());
            }

            rowNumber++;
        }
    }

    // WARNING MESSAGE
    private void printWarning(
            int rowNumber,
            String module,
            String expectedEndpoint,
            String actualUrl,
            String reason
    ) {
        System.err.println("\n");
        System.err.println("========================================");
        System.err.println("      WARNING: TEST FAILURE FOUND!");
        System.err.println("========================================");
        System.err.println("Sheet Row: " + rowNumber);
        System.err.println("Module: " + module);
        System.err.println("Actual URL: " + actualUrl);
        System.err.println("Expected Endpoint: " + expectedEndpoint);
        System.err.println("Failure Reason: " + reason);
        System.err.println("----------------------------------------");
        System.err.println("TEST EXECUTION WILL STOP!");
        System.err.println("========================================");
    }

    // NAVIGATE TO MENU PAGE URL (skip navigate if already on target URL)
    private void goToMenuPage(String menuPageUrl) {
        String targetUrl = menuPageUrl.trim();
        if (!page.url().equalsIgnoreCase(targetUrl)) {
            try {
                page.navigate(
                        targetUrl,
                        new Page.NavigateOptions()
                                .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
                                .setTimeout(TIMEOUT)
                );
            } catch (PlaywrightException pe) {
                System.err.println("goToMenuPage navigation note: " + pe.getMessage());
            }
        }
        page.waitForLoadState();
    }

    // CLICK VISIBLE EXACT TEXT
    private boolean clickVisibleText(String text) {
        try {
            Locator elements = page.getByText(
                    text,
                    new Page.GetByTextOptions().setExact(true)
            );

            int count = elements.count();

            for (int i = 0; i < count; i++) {
                Locator element = elements.nth(i);
                if (element.isVisible()) {
                    element.click(
                            new Locator.ClickOptions()
                                    .setTimeout(TIMEOUT)
                    );
                    return true;
                }
            }
        } catch (Exception e) {
            System.err.println("Unable to click '" + text + "': " + e.getMessage());
            e.printStackTrace(System.err);
        }
        return false;
    }

    // GET EXPECTED ENDPOINT PATH (supports both "/path", "path", and full URLs)
    private String getExpectedPath(String endpoint) throws Exception {
        String trimmed = endpoint.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            URI uri = new URI(trimmed);
            String path = uri.getRawPath();
            return normalizePath((path == null || path.isEmpty()) ? "/" : path);
        }
        // Strip query string if present on a relative path
        int queryIdx = trimmed.indexOf('?');
        String pathPart = (queryIdx >= 0) ? trimmed.substring(0, queryIdx) : trimmed;
        return normalizePath(pathPart);
    }

    // GET URL PATH
    private String getPath(String url) throws Exception {
        URI uri = new URI(url);
        return normalizePath(uri.getRawPath());
    }

    // GET URL ORIGIN
    private String getOrigin(String url) throws Exception {
        URI uri = new URI(url);
        return uri.getScheme() + "://" + uri.getAuthority();
    }

    // NORMALIZE URL PATH
    private String normalizePath(String path) {
        if (path == null || path.trim().isEmpty()) {
            return "/";
        }
        String normalized = path.trim();
        if (!normalized.startsWith("/")) {
            normalized = "/" + normalized;
        }
        while (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    // SAFELY READ GOOGLE SHEET CELL
    private String getCell(List<Object> row, int index) {
        if (row == null || row.size() <= index || row.get(index) == null) {
            return "";
        }
        return row.get(index).toString().trim();
    }

    // UPDATE GOOGLE SHEET COLUMNS G TO K
    private void updateGoogleSheet(
            Sheets sheetsService,
            int rowNumber,
            List<Object> values
    ) throws IOException {
        String updateRange = "'" + SHEET_NAME + "'!G" + rowNumber + ":K" + rowNumber;
        ValueRange body = new ValueRange().setValues(Collections.singletonList(values));

        sheetsService.spreadsheets()
                .values()
                .update(SPREADSHEET_ID, updateRange, body)
                .setValueInputOption("RAW")
                .execute();

        System.out.println("Google Sheet updated successfully: Row " + rowNumber);
    }
}