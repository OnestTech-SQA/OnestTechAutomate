package factory;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.Proxy;
import lombok.Getter;
import test.BaseTest;

import java.io.IOException;

public class BrowserFactory {
    private Playwright playwright;
    @Getter
    private Browser browser;

    public Browser getBrowser(String browserName, String headless) throws IOException {
        boolean isHeadless = Boolean.parseBoolean(headless);
        playwright = Playwright.create();

        switch (browserName.toLowerCase()) {
            case "chromium":
                browser = launchChromium(isHeadless, false);
                break;
            case "chrome":
                browser = launchChromium(isHeadless, true);
                break;
            case "firefox":
                browser = playwright.firefox().launch(
                        new BrowserType.LaunchOptions().setHeadless(isHeadless));
                break;
            case "webkit":
                browser = playwright.webkit().launch(
                        new BrowserType.LaunchOptions().setHeadless(isHeadless));
                break;
            default:
                throw new IllegalArgumentException("Invalid browser name.");
        }

        return browser;
    }

    private Browser launchChromium(boolean isHeadless, boolean isChromeChannel) throws IOException {
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(isHeadless)
                .setSlowMo(Double.parseDouble(BaseTest.property("slow_mo")));

        if (BaseTest.property("proxy").equals("true")) {
            options.setProxy(new Proxy(BaseTest.property("proxy_url")));
        }

        if (isChromeChannel) {
            options.setChannel("chrome");
        }

        return Playwright.create().chromium().launch(options);
    }

}

