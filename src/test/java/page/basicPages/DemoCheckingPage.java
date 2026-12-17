
package page.basicPages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.microsoft.playwright.options.WaitUntilState;
import helpers.scrapingHelper.ExcelReportHelper;
import page.BasePage;
import page.commonPage;
import page.getLocators;

public class DemoCheckingPage extends BasePage {

    private String projectRole;
    String url;

    // =====================================================
    // TIMEOUT CONFIGURATION
    // =====================================================

    private static final int NAVIGATION_TIMEOUT = 15000;
    private static final int ELEMENT_TIMEOUT = 7000;
    private static final int URL_TIMEOUT = 10000;
    private static final int LOGOUT_URL_TIMEOUT = 20000;

    public DemoCheckingPage(Page page) {
        super(page);

        page.setDefaultTimeout(ELEMENT_TIMEOUT);
        page.setDefaultNavigationTimeout(NAVIGATION_TIMEOUT);
    }

    // =====================================================
    // PROJECT ROLE
    // =====================================================

    public DemoCheckingPage selectProjectRole(String projectRole) {

        if (projectRole == null || projectRole.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ProjectNameRole cannot be empty."
            );
        }

        this.projectRole = projectRole.trim();
        setCurrentProjectRole(this.projectRole);

        System.out.println("------------------------------------");
        System.out.println("Selected Project Role: " + this.projectRole);
        System.out.println("------------------------------------");

        return this;
    }

    private String getRoleValue(String columnName) {

        if (projectRole == null || projectRole.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Select ProjectNameRole before reading sheet values."
            );
        }

        String value = getLocators.getProjectRoleValue(
                projectRole,
                columnName
        );

        return value == null ? "" : value.trim();
    }

    // =====================================================
    // URL METHODS
    // =====================================================

    private String getProjectUrl() {

        url = getRoleValue("URL");

        if (url.isEmpty()) {
            throw new RuntimeException(
                    "URL is empty for: " + projectRole
            );
        }

        return url.replaceAll("/+$", "");
    }

    private String buildUrl(String endpoint) {

        return getProjectUrl() + "/" +
                (endpoint == null ? "" : endpoint.replaceAll("^/+", ""));
    }

    private boolean sameUrl(String actual, String expected) {

        return actual.replaceAll("/+$", "")
                .equals(expected.replaceAll("/+$", ""));
    }

    private DemoCheckingPage printNavigationInfo(String targetUrl) {

        System.out.println("Project Role: " + projectRole);
        System.out.println("Navigating URL: " + targetUrl);

        return this;
    }

    private DemoCheckingPage navigateToWebsite(String targetUrl) {

        try {

            Response response = page.navigate(
                    targetUrl,
                    new Page.NavigateOptions()
                            .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
                            .setTimeout(NAVIGATION_TIMEOUT)
            );

            checkResponseStatus(response, targetUrl);

            System.out.println("Navigation completed.");
            System.out.println("Current URL: " + page.url());

        } catch (TimeoutError e) {

            System.err.println("Navigation timed out: " + targetUrl);
            System.err.println("Current URL: " + page.url());

            throw e;
        }

        return this;
    }

    private DemoCheckingPage checkResponseStatus(
            Response response,
            String targetUrl) {

        if (response != null) {

            int status = response.status();

            System.out.println("HTTP Response Status: " + status);

            if (status >= 400) {
                throw new RuntimeException(
                        "HTTP status " + status + " for URL: " + targetUrl
                );
            }
        }

        return this;
    }

    // =====================================================
    // LOGIN PAGE
    // =====================================================

    public DemoCheckingPage waitForLoginPage() {

        String locator = getRoleValue("UserLocator");

        if (locator.isEmpty()) {
            return this;
        }

        page.locator(locator).first().waitFor(
                new Locator.WaitForOptions()
                        .setState(WaitForSelectorState.VISIBLE)
                        .setTimeout(ELEMENT_TIMEOUT)
        );

        System.out.println("Login page is ready.");
        System.out.println("Current URL: " + page.url());

        return this;
    }

    public DemoCheckingPage enterUsername() {

        String locator = getRoleValue("UserLocator");
        String username = getRoleValue("User");

        if (locator.isEmpty() || username.isEmpty()) {
            return this;
        }

        page.locator(locator).first().fill(username);

        System.out.println("Username entered.");

        return this;
    }

    public DemoCheckingPage enterPassword() {

        String locator = getRoleValue("PasswordLocator");
        String password = getRoleValue("Password");

        if (locator.isEmpty() || password.isEmpty()) {
            return this;
        }

        page.locator(locator).first().fill(password);

        System.out.println("Password entered.");

        return this;
    }

    public DemoCheckingPage clickLogin() {

        String locator = getRoleValue("LoginLocator");

        if (locator.isEmpty()) {
            return this;
        }

        page.locator(locator).first().click();

        System.out.println("Login button clicked.");

        return this;
    }

    // =====================================================
    // DASHBOARD
    // =====================================================

    public DemoCheckingPage waitForDashboardPage() {

        String endpoint = getRoleValue("LandingEndpoint");

        if (endpoint.isEmpty()) {
            throw new IllegalStateException(
                    "LandingEndpoint is empty for: " + projectRole
            );
        }

        String expectedUrl = buildUrl(endpoint);

        System.out.println("Waiting for dashboard...");
        System.out.println("Expected URL: " + expectedUrl);

        try {

            page.waitForURL(
                    currentUrl -> sameUrl(
                            currentUrl.toString(),
                            expectedUrl
                    ),
                    new Page.WaitForURLOptions()
                            .setTimeout(URL_TIMEOUT)
            );

            System.out.println("Dashboard page is ready.");
            System.out.println("Current URL: " + page.url());

        } catch (TimeoutError e) {

            System.err.println("DASHBOARD WAIT FAILED");
            System.err.println("Project Role: " + projectRole);
            System.err.println("Expected URL: " + expectedUrl);
            System.err.println("Actual URL: " + page.url());

            try {
                System.err.println("Page Title: " + page.title());
            } catch (RuntimeException titleError) {
                System.err.println("Could not read page title.");
            }

            throw e;
        }

        return this;
    }

    private DemoCheckingPage verifyDashboardUrl() {

        String expectedUrl = buildUrl(
                getRoleValue("LandingEndpoint")
        );

        if (!sameUrl(page.url(), expectedUrl)) {

            throw new IllegalStateException(
                    "Dashboard URL mismatch. Expected: " + expectedUrl +
                            " | Actual: " + page.url()
            );
        }

        System.out.println(
                "Dashboard URL verified: " + page.url()
        );

        return this;
    }

    // =====================================================
    // LOGOUT
    // =====================================================


    public DemoCheckingPage logout() {

        System.out.println("Starting logout: " + projectRole);

        clickProfile();
        clickLogout();
        waitForLoginPageAfterLogout();

        System.out.println("Logout verified successfully.");

        return this;
    }


// =====================================================
// LOGOUT
// =====================================================

    // Expand profile menu only.
    private DemoCheckingPage clickProfile() {

        String profileLocator = getRoleValue("ProfileLocator");

        if (profileLocator.isEmpty()) {
            return this;
        }

        Locator profile = page.locator(profileLocator).first();

        profile.waitFor(
                new Locator.WaitForOptions()
                        .setState(WaitForSelectorState.VISIBLE)
                        .setTimeout(ELEMENT_TIMEOUT)
        );

        profile.click();

        System.out.println("Profile menu trigger clicked.");

        // Wait until the Logout button appears in the expanded menu.
        String logoutLocator = getRoleValue("LogoutLocator");

        if (logoutLocator.isEmpty()) {
            throw new IllegalStateException(
                    "LogoutLocator is empty for: " + projectRole
            );
        }

        page.locator(logoutLocator).first().waitFor(
                new Locator.WaitForOptions()
                        .setState(WaitForSelectorState.VISIBLE)
                        .setTimeout(5000)
        );

        System.out.println("Profile menu expanded. Logout button is visible.");

        return this;
    }


    // Click Logout only.
    private DemoCheckingPage clickLogout() {

        String logoutLocator = getRoleValue("LogoutLocator");

        Locator logout = page.locator(logoutLocator).first();

        logout.click(
                new Locator.ClickOptions().setTimeout(5000)
        );

        System.out.println("Logout button clicked.");

        return this;
    }


    public void waitForLoginPageAfterLogout() {

        String loginEndpoint = getRoleValue("LoginEndpoint");
        String configuredUrl = getRoleValue("URL");

        if (loginEndpoint.isEmpty() && configuredUrl.isEmpty()) {
            throw new IllegalStateException(
                    "Both LoginEndpoint and URL are empty for: " + projectRole
            );
        }

        page.waitForURL(
                currentUrl -> {
                    String actualUrl = currentUrl.toString();

                    boolean loginMatched =
                            !loginEndpoint.isEmpty()
                                    && sameUrl(actualUrl, buildUrl(loginEndpoint));

                    boolean urlMatched =
                            !configuredUrl.isEmpty()
                                    && sameUrl(actualUrl, configuredUrl);

                    return loginMatched || urlMatched;
                },
                new Page.WaitForURLOptions()
                        .setTimeout(LOGOUT_URL_TIMEOUT)
        );

        System.out.println("Logout redirect verified.");
        System.out.println("Current URL: " + page.url());
    }


    // =====================================================
    // ERROR REPORTING
    // =====================================================

// =====================================================
// EXECUTION REPORTING
// =====================================================

    private void reportResult(String status) {

        if (projectRole == null || projectRole.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot report result. Project role is empty."
            );
        }

        ExcelReportHelper.highlightFailedRow(projectRole, status);

        System.out.println(
                "Execution Report: " + projectRole + " - " + status
        );
    }


    // =====================================================
    // COMPLETE LOGIN FLOW
    // =====================================================


// =====================================================
// COMPLETE LOGIN FLOW
// =====================================================



    public DemoCheckingPage login() {

        commonPage commPage = new commonPage(page);
        commPage.maximizeWindow();

        try {

            // =========================================
            // STEP 1: VALIDATE PROJECT ROLE
            // =========================================

            if (projectRole == null || projectRole.trim().isEmpty()) {
                throw new IllegalStateException(
                        "Select ProjectNameRole before calling login()."
                );
            }

            // =========================================
            // STEP 2: PREPARE LOGIN URL
            // =========================================

            String loginUrl = buildUrl(
                    getRoleValue("LoginEndpoint")
            );

            boolean hasRoleButton =
                    !getRoleValue("RoleButtonLocator").isEmpty();

            System.out.println("\n====================================");
            System.out.println("PROJECT LOGIN: " + projectRole);
            System.out.println("LOGIN URL: " + loginUrl);
            System.out.println("====================================");

            // =========================================
            // STEP 3: OPEN LOGIN PAGE
            // =========================================

            printNavigationInfo(loginUrl)
                    .navigateToWebsite(loginUrl)
                    .waitForLoginPage();

            // =========================================
            // STEP 4: ROLE SELECTION / LOGIN
            // =========================================

            if (hasRoleButton) {

                System.out.println("Role selection detected.");

                validateRoleButton();

                clickOnRoleButton();

                System.out.println("Role button clicked.");

                // =====================================
                // STEP 5: CHECK USERNAME AND PASSWORD
                // =====================================

                if (isUserFieldFilled()) {

                    System.out.println(
                            "Username and Password fields are already filled."
                    );

                    clickLogin();

                } else {

                    System.out.println(
                            "Username and Password fields are empty."
                    );

                    enterUsername()
                            .enterPassword()
                            .clickLogin();
                }

            } else {

                System.out.println(
                        "No role selection required. Using manual login."
                );

                enterUsername()
                        .enterPassword()
                        .clickLogin();
            }

            // =========================================
            // STEP 6: VERIFY DASHBOARD
            // =========================================

            waitForDashboardPage()
                    .verifyDashboardUrl();

            System.out.println(
                    "Dashboard verified successfully."
            );

            // =========================================
            // STEP 7: LOGOUT
            // =========================================

            logout();

            System.out.println(
                    "Logout verified successfully."
            );

            // =========================================
            // STEP 8: REPORT PASS
            // =========================================

            reportResult("PASS");

            return this;

        } catch (RuntimeException | Error e) {

            // =========================================
            // FAILURE REPORTING
            // =========================================

            try {

                reportResult("FAIL");

            } catch (RuntimeException | Error reportError) {

                e.addSuppressed(reportError);

                System.err.println(
                        "Failure reporting also failed: "
                                + reportError.getMessage()
                );
            }

            System.err.println("\n====================================");
            System.err.println("LOGIN EXECUTION FAILED");
            System.err.println("Project Role: " + projectRole);
            System.err.println("Current URL: " + page.url());
            System.err.println("Original Error: " + e.getMessage());
            System.err.println("====================================");

            throw e;
        }
    }



    // =====================================================
    // DYNAMIC ROLE BUTTON
    // =====================================================

    private DemoCheckingPage clickOnRoleButton() {

        String roleName = getRoleValue("RoleName");

        if (roleName.isEmpty()) {
            return this;
        }

        OT_clickByDynamicLocator(
                "RoleButtonLocator",
                roleName
        );

        System.out.println(
                roleName + " Role Button Clicked."
        );

        return this;
    }

    public DemoCheckingPage validateRoleButton() {

        String roleName = getRoleValue("RoleName");
        String buttonLocator = getRoleValue("RoleButtonLocator");

        if (roleName == null || roleName.trim().isEmpty()
                || buttonLocator == null || buttonLocator.trim().isEmpty()) {
            throw new AssertionError(
                    "RoleName or RoleButtonLocator is missing for: " + projectRole
            );
        }

        // Replace {dynamic} with the expected role name
        String actualLocator = buttonLocator.replace("{dynamic}", roleName);

        System.out.println("Checking role button: " + roleName);
        System.out.println("Expected locator: " + actualLocator);

        try {
            Locator button = page.locator(actualLocator).first();

            button.waitFor(
                    new Locator.WaitForOptions()
                            .setState(WaitForSelectorState.VISIBLE)
                            .setTimeout(5000)
            );

            System.out.println("ROLE BUTTON PRESENT: " + roleName);

        } catch (Exception e) {

            System.out.println("ROLE BUTTON MISSING: " + roleName);

            // Highlight the corresponding Excel row
            ExcelReportHelper.highlightFailedRow(
                    "Copy of AnyProjectDemoChecking",
                    projectRole
            );

            throw new AssertionError(
                    "BUTTON MISSING: " + roleName
                            + " | Project: " + projectRole
                            + " | Locator: " + actualLocator,
                    e
            );
        }

        return this;
    }
    // =====================================================
    // PUBLIC VALUE ACCESS
    // =====================================================


    private boolean isUserFieldFilled() {

        String userLocator = getRoleValue("UserLocator");
        String passwordLocator = getRoleValue("PasswordLocator");

        if (userLocator == null || userLocator.isBlank()
                || passwordLocator == null || passwordLocator.isBlank()) {

            System.out.println(
                    "Username or Password locator is missing."
            );

            return false;
        }

        try {

            Locator userField = page.locator(userLocator).first();
            Locator passwordField = page.locator(passwordLocator).first();

            if (!userField.isVisible() || !passwordField.isVisible()) {
                return false;
            }

            String username = userField.inputValue();
            String password = passwordField.inputValue();

            boolean userFilled =
                    username != null && !username.trim().isEmpty();

            boolean passwordFilled =
                    password != null && !password.trim().isEmpty();

            System.out.println("Username populated: " + userFilled);
            System.out.println("Password populated: " + passwordFilled);

            return userFilled && passwordFilled;

        } catch (RuntimeException e) {

            System.out.println(
                    "Credential detection error: " + e.getMessage()
            );

            return false;
        }
    }

    public String getValue(String columnName) {
        return getRoleValue(columnName);
    }
}
