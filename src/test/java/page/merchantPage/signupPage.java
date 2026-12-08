package page.merchantPage;

import com.microsoft.playwright.Page;
import page.BasePage;

public class signupPage extends BasePage {
    /**
     * Constructor to initialize the page object.
     *
     * @param page The Playwright Page object.
     */
    public signupPage(Page page) {
        super(page);
    }
    public signupPage clickOnRegisterButton() {
        //OT_clickByLocator("googleSearchField");
        OT_fillByLocator("googleSearchField", "Hello");
        OT_clickEnterButton();
        return this;
    }
}
