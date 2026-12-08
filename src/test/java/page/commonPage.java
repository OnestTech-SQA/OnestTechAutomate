package page;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;

import java.awt.*;

import static utils.InternetChecker.waitForInternet;


public class commonPage extends BasePage {
    private final BrowserContext contextOptions;

    public commonPage(Page page) {
        super(page);
        this.contextOptions = page.context();
    }
    public commonPage maximizeWindow() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) screenSize.getWidth();
        int height = (int) screenSize.getHeight();
        System.out.printf("" + width);
        System.out.printf("" + height);
        page.setViewportSize(width, height);
        return this;
    }
    public commonPage navigateTo(String url) {
        boolean connected = waitForInternet(10, 120);
        if (!connected) {
            System.out.println("No internet connection. Please check your network.");
        }
        page.navigate(url);
        return this;
    }


}



