package test.merchantTest;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import org.testng.annotations.Test;
import page.commonPage;
import page.merchantPage.GatheringMenuLists;
import page.merchantPage.LoginPage;
import test.BaseTest;

import java.util.regex.Pattern;

public class signUpTest extends BaseTest {


//    @Test
//    public void MarchantSignUp() throws Exception {

    /// /     commonPage commonPage = new commonPage(page);
    /// /        signupPage signUpPage = new signupPage(page);
    /// /     commonPage
    /// /             .navigateTo(property("base_url"))
    /// /             .maximizeWindow();
    /// /        signUpPage
    /// /                .clickOnRegisterButton();


    @Test
    public void signUpTest() throws Exception {
        commonPage commonPage = new commonPage(page);
        // Navigate to base URL
        commonPage.navigateTo(property("base_url"))
                .maximizeWindow();

        // Login
        LoginPage loginPage = new LoginPage(page);
        loginPage.enterEmail()
                .enterPassword()
                .clickOnLoginButton();
        clickAllowIfShown();

//gathering menu lists
        GatheringMenuLists createMenuList = new GatheringMenuLists(page);
        createMenuList.discoverAndExport(property("base_url")+"/admin/dashboard");
        // Check all menu items and submenus
//        checkMenuItems checkMenu = new checkMenuItems(page);
//        checkMenu.checkMenuURLs();

    }

    private void clickAllowIfShown() {
        try {
            Locator allow = page.locator(
                    "button:has-text('Allow'), [role='button']:has-text('Allow'), a:has-text('Allow')").first();
            allow.click(new Locator.ClickOptions().setTimeout(5000));
            System.out.println("Clicked Allow");
        } catch (Exception ignored) {
            // no Allow popup this time
        }
    }
}

