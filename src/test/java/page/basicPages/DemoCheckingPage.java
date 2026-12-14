package page.basicPages;

import com.microsoft.playwright.Page;
import page.BasePage;

import static org.testng.AssertJUnit.assertEquals;

public class DemoChecking extends BasePage {
    String projectName = "TrustedHRM";

    /**
     * Constructor to initialize the page object.
     *
     * @param page The Playwright Page object.
     */
    public DemoChecking(Page page) {
        super(page);
    }

    public DemoChecking open() {

        String url = OT_getDynamicText("loginHeader", projectName);
        page.navigate(url);
        OT_verifyTextPresent(projectName);
        return this;
    }

    public DemoChecking enterUsername() {
        if (OT_getText("User").isEmpty()) {
            System.out.println("No UserName There");
            return this;
        } else {
            String username = OT_getText("User");
            if (username.equals(OT_getDynamicText("loginHeader", projectName))) {
                OT_fillByLocator("UserLocator", username);

            }
            return this;
        }
    }

    public DemoChecking enterPassword() {
        if (OT_getText("Password").isEmpty()) {
            System.out.println("No Password There");
            return this;
        } else {
            String pwd = OT_getText("Password");
            if (pwd.equals(OT_getDynamicText("loginHeader", projectName))) {
                OT_fillByLocator("PasswordLocator", pwd);
            }
        }
        return this;

    }

    public DemoChecking clickLogin() {
        OT_clickByLocator("LoginLocator");

        if (!OT_getText("LoginLocator").isEmpty()) {
            String matchEndpoint= OT_getText("LandingEndpoint");
            assertEquals(OT_getCurrentUrl(), matchEndpoint);
            OT_verifyTextPresent(projectName);
            return this;
        }
        else {
            System.out.println("Not found the login button There");

        }

        return this;

    }

    /**
     * Clicks the profile menu only if it exists on the page.
     */
    public DemoChecking clickProfileIfNeeded() {
        OT_clickByLocator("ProfileLocator");
        return this;
    }

    public DemoChecking clickLogout() {
        OT_clickByLocator("LogoutLocator");
        String url = OT_getDynamicText("loginHeader", projectName);
        assertEquals("Not matched", OT_getCurrentUrl(), url);
        OT_verifyTextPresent(projectName);
        return this;
    }


}
