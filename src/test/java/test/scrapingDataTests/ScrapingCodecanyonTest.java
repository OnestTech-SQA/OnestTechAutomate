package page.scrapingDataPages;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import helpers.scrapingHelper.ExcelReportHelper;
import org.testng.annotations.Test;
import test.BaseTest;

import java.util.List;

public class scrapingCodecanyonTest extends BaseTest {

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    private scrapingCodecanyonPage portfolioPage;

    @Test
    public void scrapeTest(String projectRole) {

        scrapingCodecanyonPage portfolio =
                new scrapingCodecanyonPage(page);

        portfolio.openPortfolio();

        List<scrapingCodecanyonPage.ProjectInfo> phpProjects =
                portfolio.scrapePhpProjects();

// Pass phpProjects to your ExcelReportHelper.
        ExcelReportHelper.saveProjectReport(
                phpProjects,
                "target/reports/OnestTech_Project_Report.xlsx"
        );
    }
}
