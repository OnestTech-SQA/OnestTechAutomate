package page.merchantPage;

import com.microsoft.playwright.Page;
import page.BasePage;

import java.io.IOException;

import static test.BaseTest.property;

public class LoginPage extends BasePage {

    /**
     * Constructor to initialize the page object.
     *
     * @param page The Playwright Page object.
     */
    public LoginPage(Page page) {
        super(page);
    }


    public LoginPage enterEmail() throws IOException {

        OT_fillByLocator("emailField", property("email"));

        return this;
    }

    public LoginPage enterPassword() throws IOException {

        OT_fillByLocator("passwordField", property("password"));

        return this;
    }

    public LoginPage clickOnLoginButton() {

        OT_clickByLocator("loginButton");

        return this;
    }

}