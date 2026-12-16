package test;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;
import factory.BrowserFactory;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.*;
import org.testng.annotations.Optional;
import page.BasePage;
import page.commonPage;
import page.getLocators;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static utils.InternetChecker.waitForInternet;
import static utils.constant.config;

public class BaseTest {

    private static final Path AUTH_STATE_PATH = Paths.get("auth.json");
    private final BrowserFactory browserFactory = new BrowserFactory();
    public List<NetworkData> networkDataList;
    protected Page page;
    protected BrowserContext context;
    protected BasePage basePage;
    protected BasePage commonPage;
    private String browserName;


    @BeforeSuite
    public static void setUpAll() throws IOException, InterruptedException, GeneralSecurityException {
        boolean connected = waitForInternet(10, 120);
        if (!connected) {
            System.out.println("No internet connection. Please check your network.");
            getLocators.loadWorkbook();      // fall back to the last downloaded copy
            return;
        }
        getLocators.downloadFreshSheet();
    }

    public static String property(String value) throws IOException {
        FileReader reader = new FileReader(config());
        Properties prop = new Properties();
        prop.load(reader);
        return prop.getProperty(value);
    }

    @BeforeMethod
    @Parameters({"browserName", "headless"})
    public void setUp(@Optional("chrome") String browserName, @Optional("false") String headless) throws IOException {
        this.browserName = browserName;
        // Initialize and store the browser instance
        browserFactory.getBrowser(browserName, headless);
        Path downloadPath = Paths.get("downloads"); // Set your desired directory

        // Create context with video, auth state, etc.
        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions()
                .setRecordVideoDir(Paths.get("videos/"))
                .setRecordVideoSize(1280, 720)
                .setIgnoreHTTPSErrors(true).setAcceptDownloads(true);

        if (Files.exists(AUTH_STATE_PATH)) {
            System.out.println("✅ Using saved authentication state.");
            // contextOptions.setStorageStatePath(AUTH_STATE_PATH);
        }

        context = browserFactory.getBrowser().newContext(contextOptions);
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true).setSources(true)
        );
        page = context.newPage();

        networkDataList = new ArrayList<>();

        page.onRequest(request -> {
            NetworkData data = new NetworkData();
            data.requestUrl = request.url();
            data.requestMethod = request.method();

            // Extract headers from the request
            data.requestHeaders = new HashMap<>();
            request.headers().forEach(data.requestHeaders::put);

            networkDataList.add(data);
        });

        page.onResponse(response -> {
            for (NetworkData data : networkDataList) {
                if (data.requestUrl.equals(response.url())) {
                    try {
                        // Run response.text() with a timeout of 30 seconds
                        CompletableFuture<String> bodyFuture = CompletableFuture.supplyAsync(response::text);
                        data.responseBody = bodyFuture.orTimeout(60, TimeUnit.SECONDS).join();
                        data.responseStatus = response.status();
                    } catch (Exception e) {
                        data.responseBody = "[Unable to read response body within timeout]";
                    }
                    break;
                }
            }
        });

        page.setDefaultTimeout(600000);

        commonPage = new commonPage(page);
        basePage = new BasePage(page);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result, ITestContext context1) throws IOException {
        LocalDateTime currentDateTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
        String formattedDateTime = formatter.format(currentDateTime);
        String resultName = result.getName() + "_chrome_" + formattedDateTime;
        Path screenshotPath = Paths.get("./target/screenshots/" + resultName + ".png");

        page.screenshot(new Page.ScreenshotOptions().setPath(screenshotPath));
        attachScreenshotToAllureReport(resultName, screenshotPath);

        Path videoPath = page.video().path();
        System.out.println("Video path: " + videoPath);
        String traceName = result.getMethod().getMethodName() + context1.getCurrentXmlTest().getParameter("id") + "-trace.zip";
        File traceFile = new File("trace/" + traceName);

        // Stop tracing and export it
        context.tracing().stop(new Tracing.StopOptions()
                .setPath(traceFile.toPath()));
        try (FileInputStream fis = new FileInputStream(traceFile)) {
            Allure.addAttachment("Playwright Trace - " + result.getMethod().getMethodName(), "application/zip", fis, ".zip");
        } catch (IOException e) {
            e.printStackTrace();
        }
        context.close();
        attachVideo(resultName, videoPath);
        page.context().browser().close();
    }

    @AfterSuite
    public void afterSuite() throws IOException {
        Path authStatePath = Paths.get("auth.json");
        if (Files.exists(authStatePath)) {
            Files.delete(authStatePath);
        }
    }

    @Attachment(value = "Test Recording", type = "video/webm", fileExtension = ".webm")
    public void attachVideo(String resultName, Path screenshotPath) throws IOException {
        Allure.addAttachment(resultName, new ByteArrayInputStream(Files.readAllBytes(screenshotPath)));
    }

    @Attachment(type = "image/png")
    private void attachScreenshotToAllureReport(String resultName, Path screenshotPath) throws IOException {
        Allure.addAttachment(resultName, new ByteArrayInputStream(Files.readAllBytes(screenshotPath)));
    }

    public Page switchToNewPage(int pageNumber) {
        List<Page> pages = context.pages();
        if (pageNumber < pages.size()) {
            page = pages.get(pageNumber);
            basePage.updatePage(page);
            page.bringToFront();
            page.bringToFront(); // Ensure the page is focused
            System.out.println("✅ Switched to new page: " + page.url());
        } else {
            System.out.println("⚠️ Invalid page number. Total open pages: " + pages.size());
        }
        return page;
    }

    public String getRequestHeaderAuthorization() {
        AtomicReference<String> authorizationToken = new AtomicReference<>();
        page.onRequest(request -> {
            request.headers().forEach((key, value) -> {
                if (key.toLowerCase().contains("authorization")) {
                    authorizationToken.set(value);
                }
            });
        });
        return authorizationToken.get();
    }

    public static class NetworkData {
        public String requestUrl;
        public String requestMethod;
        public String responseBody;
        public int responseStatus;
        public Map<String, String> requestHeaders; // Add this line
    }
}