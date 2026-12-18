package page;

import com.microsoft.playwright.*;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class codecanyonProjectTraverse {
    static final List<String> LINKS = List.of(
            "https://codecanyon.net/user/onesttech/portfolio"
    );
    // Credentials text that should appear in each item's description (edit this)
    static final String CRED_TEXT = "admin@demo.com";

    static void waitIfChallenge(Page page) {
        for (int i = 0; i < 60; i++) {   // up to ~2 minutes for you to solve it
            String t = page.title().toLowerCase();
            if (!t.contains("just a moment") && !t.contains("verify")) return;
            if (i == 0) System.out.println("  -> Verification page: please complete it in the browser window.");
            page.waitForTimeout(2000);
        }
    }

    public static void main(String[] args) {
        try (Playwright pw = Playwright.create()) {
            BrowserContext ctx = pw.chromium().launchPersistentContext(
                    Path.of("browser-profile"),
                    new BrowserType.LaunchPersistentContextOptions().setHeadless(false));
            Page page = ctx.newPage();

            for (String url : LINKS) {
                List<String> problems = new ArrayList<>();
                try {
                    Response r = page.navigate(url);
                    waitIfChallenge(page);
                    page.waitForLoadState();

                    if (r != null && r.status() == 404) {
                        problems.add("item page not found (404)");
                    } else {
                        // credentials presence in description
                        Locator desc = page.locator(".user-html");
                        String text = desc.count() > 0 ? desc.first().innerText() : "";
                        if (!text.contains(CRED_TEXT)) problems.add("credentials text missing in description");

                        // live preview link
                        Locator live = page.locator("a:has-text('Live Preview')");
                        if (live.count() == 0) {
                            problems.add("no Live Preview link");
                        } else {
                            String href = (String) live.first().evaluate("e => e.href");
                            Response d = page.navigate(href);
                            if (d == null || d.status() >= 400)
                                problems.add("live preview HTTP " + (d == null ? "none" : d.status()));
                        }
                    }
                } catch (Exception e) {
                    problems.add("error: " + e.getMessage());
                }
                System.out.println((problems.isEmpty() ? "[OK]   " : "[FAIL] ") + url
                        + (problems.isEmpty() ? "" : " : " + String.join(", ", problems)));
                page.waitForTimeout(3000);
            }
            ctx.close();
        }
    }
}

