package page.merchantPage;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitUntilState;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Scrapes the visible menu text of the SIDEBAR and HEADER navbar from a single,
 * already-authenticated page, including child items that only appear after a
 * hover or a click (dropdowns, flyouts, collapsed groups).
 *
 * Language switchers are ignored.
 *
 * Usage (same Page that is already logged in):
 *   new GatheringMenuLists(page).discoverAndExport();   // page is already on the menu page
 */
public class GatheringMenuLists {

    private static final String OUTPUT_FILE = "target/reports/Menu_Inventory.xlsx";
    private static final int HOVER_WAIT_MS = 350;
    private static final int CLICK_WAIT_MS = 450;
    private static final int MAX_LEVELS = 4;

    /** Never click items that look destructive (hover is still allowed). */
    private static final Pattern DANGEROUS = Pattern.compile(
            "(?i).*(log\\s*-?out|sign\\s*-?out|delete|remove|deactivate|disable|reset|clear).*");

    private final Page page;
    private Map<String, String> idByKey = new HashMap<>();
    private boolean recovered = false;
    /** set when window.__ms disappeared (page reloaded / navigated during a probe) */
    private boolean helpersLost = false;

    public GatheringMenuLists(Page page) {
        this.page = page;
    }

    // ------------------------------------------------------------------ models

    public static class MenuRecord {
        public final String menuPageUrl;
        public final String navType;
        public final String module;
        public final String child1;
        public final String child2;
        public final String child3;
        public final String menuText;
        public final int level;
        public final String fullPath;
        public final String revealedBy;

        public MenuRecord(String menuPageUrl, String navType, String module, String child1,
                          String child2, String child3, String menuText, int level,
                          String fullPath, String revealedBy) {
            this.menuPageUrl = menuPageUrl;
            this.navType = navType;
            this.module = module;
            this.child1 = child1;
            this.child2 = child2;
            this.child3 = child3;
            this.menuText = menuText;
            this.level = level;
            this.fullPath = fullPath;
            this.revealedBy = revealedBy;
        }
    }

    private static class Node {
        String id;
        String navType;
        String text;
        String key;
        int level;
        List<String> path = new ArrayList<>();
        boolean realLink;
        boolean popup;
    }

    private static class Fresh {
        String id;
        String text;
        int level;
        boolean realLink;
        boolean popup;
    }

    // ------------------------------------------------------------ entry point

    /**
     * Scrapes the menu of the page that is currently open (no navigation, no login handling).
     * The Page must already be on the page that shows the sidebar / header menu.
     */
    public List<MenuRecord> discoverAndExport(String baseUrl) throws Exception {
        System.out.println("Scraping menu text from current page: " + page.url());

        waitForMenu();
        expandMenus();
        page.waitForTimeout(800);

        String menuPageUrl = page.url();
        List<MenuRecord> inventory = onlyLeaves(scanMenuRecords(menuPageUrl));
        saveWorkbook(inventory);

        inventory.forEach(r -> System.out.println(r.navType + " | " + r.fullPath));
        System.out.println("------------------------------------");
        System.out.println("MENU SCRAPE COMPLETED");
        System.out.println("Total menu items: " + inventory.size());
        System.out.println("Excel file: " + OUTPUT_FILE);
        System.out.println("------------------------------------");
        return inventory;
    }

    public static String outputFile() {
        return OUTPUT_FILE;
    }

    // ---------------------------------------------------------------- helpers

    private void waitIdle() {
        try {
            page.waitForLoadState(LoadState.NETWORKIDLE, new Page.WaitForLoadStateOptions().setTimeout(8000));
        } catch (Exception ignored) {
            // some apps keep polling; continue anyway
        }
    }

    /** Waits for the sidebar, closing any popup that appears while waiting. */
    private void waitForMenu() {
        Locator menu = page.locator("aside, nav, [role='navigation'], "
                + "[class*='sidebar' i], [id*='sidebar' i], [class*='sidenav' i]");
        long end = System.currentTimeMillis() + 20000;

        while (System.currentTimeMillis() < end) {
            dismissPopups();
            try {
                if (menu.count() > 0 && menu.first().isVisible()) {
                    dismissPopups();
                    return;
                }
            } catch (Exception ignored) {
                // page still loading
            }
            page.waitForTimeout(500);
        }
        System.out.println("WARNING: no menu container appeared within 20s on " + page.url());
    }

    /** Opens collapsed groups. Skips real links and language toggles. */
    private void expandMenus() {
        String notLang = ":not([class*='lang' i]):not([id*='lang' i]):not([aria-label*='lang' i])"
                + ":not([class*='locale' i]):not([aria-label*='locale' i])";
        String selector = "[aria-expanded='false']:not([href])" + notLang + ", "
                + "button[data-state='closed']:not([href])" + notLang;

        for (int round = 0; round < 10; round++) {
            Locator toggles = page.locator(selector);
            int count = toggles.count();
            if (count == 0) break;

            boolean opened = false;
            for (int i = 0; i < count; i++) {
                try {
                    Locator item = toggles.nth(i);
                    if (item.isVisible()) {
                        dismissPopups();
                        item.click(new Locator.ClickOptions().setTimeout(1500));
                        page.waitForTimeout(150);
                        dismissPopups();
                        opened = true;
                    }
                } catch (Exception ignored) {
                    // element moved/detached after a previous click
                }
            }
            if (!opened) break;
        }
    }

    /**
     * Closes app popups / modals / announcements that cover the menu. Tries the close button,
     * then a Close/Skip/Later/Cancel/OK style button, then Escape, and as a last resort
     * removes the popup from the DOM. Menu dropdowns are never touched.
     */
    private void dismissPopups() {
        try {
            for (int i = 0; i < 3; i++) {
                if (popupJs("check") == 0) return;
                popupJs("click");
                page.waitForTimeout(300);
            }
            if (popupJs("check") > 0) {
                page.keyboard().press("Escape");
                page.waitForTimeout(300);
            }
            if (popupJs("check") > 0) {
                popupJs("remove");
            }
        } catch (Exception ignored) {
            // page navigating; nothing to dismiss
        }
    }

    private int popupJs(String mode) {
        Object r = page.evaluate(DISMISS_JS, mode);
        return r instanceof Number ? ((Number) r).intValue() : 0;
    }

    private void resetUi() {
        try {
            page.keyboard().press("Escape");
            page.mouse().move(1, 1);
            page.waitForTimeout(250);
            dismissPopups();
            page.evaluate("() => window.__ms && window.__ms.release()");
        } catch (Exception ignored) {
            // best effort
        }
    }

    private boolean helpersAlive() {
        try {
            return Boolean.TRUE.equals(page.evaluate("() => !!window.__ms"));
        } catch (Exception e) {
            return false;
        }
    }

    private void ensureHelpers() {
        page.evaluate(HELPERS_JS);
    }

    // ------------------------------------------------------------- main scan

    private List<MenuRecord> scanMenuRecords(String menuPageUrl) {
        ensureHelpers();

        List<Node> nodes = baseline();
        List<MenuRecord> out = new ArrayList<>();
        Set<String> seenKeys = new HashSet<>();

        for (int i = 0; i < nodes.size(); i++) {
            Node n = nodes.get(i);

            if (seenKeys.add(n.key)) {
                out.add(record(menuPageUrl, n.navType, n.path, "STATIC"));
            }

            // children already visible in the static scan: nothing to reveal
            boolean hasStaticKids = i + 1 < nodes.size()
                    && nodes.get(i + 1).navType.equals(n.navType)
                    && nodes.get(i + 1).level > n.level;
            if (hasStaticKids) continue;

            boolean isHeader = n.navType.equals("HEADER");
            if (!(isHeader || !n.realLink || n.popup)) continue; // plain sidebar link

            if (helpersLost || !helpersAlive()) {
                recover(menuPageUrl); // page was reloaded since the last item
            }
            dismissPopups();
            String id = idByKey.getOrDefault(n.key, n.id);
            recovered = false;
            probe(menuPageUrl, n.navType, n.path, id, n.realLink, n.popup,
                    !n.realLink || n.popup, out, seenKeys);
            resetUi();
        }
        return out;
    }

    /**
     * Hovers (then, if allowed, clicks) one menu item and records whatever new
     * menu text appears, then recurses into the new items.
     */
    private void probe(String menuPageUrl, String navType, List<String> parentPath, String id,
                       boolean realLink, boolean popup, boolean allowClick,
                       List<MenuRecord> out, Set<String> seenKeys) {
        if (recovered || parentPath.size() >= MAX_LEVELS) return;

        Locator loc = page.locator("[data-ms-id='" + id + "']").first();
        try {
            if (loc.count() == 0 || !loc.isVisible()) return;
        } catch (Exception e) {
            return;
        }

        String label = parentPath.get(parentPath.size() - 1);
        String startUrl = page.url();
        String reveal = "HOVER";
        List<Fresh> kids = Collections.emptyList();

        try {
            loc.hover(new Locator.HoverOptions().setTimeout(1500));
            page.waitForTimeout(HOVER_WAIT_MS);
            dismissPopups();
            kids = fresh();
        } catch (Exception ignored) {
            // not hoverable
        }

        if (helpersLost || !page.url().equals(startUrl)) {
            recover(menuPageUrl); // hovering somehow reloaded the page
            return;
        }

        if (kids.isEmpty() && allowClick && !DANGEROUS.matcher(label).matches()) {
            String before = page.url();
            try {
                loc.click(new Locator.ClickOptions().setTimeout(1500));
                page.waitForTimeout(CLICK_WAIT_MS);
            } catch (Exception ignored) {
                // not clickable
            }
            try {
                page.waitForLoadState(LoadState.DOMCONTENTLOADED, new Page.WaitForLoadStateOptions().setTimeout(3000));
            } catch (Exception ignored) {
                // still navigating; handled below
            }
            if (!page.url().equals(before) || !helpersAlive()) {
                recover(menuPageUrl); // the click navigated away or reloaded the page
                return;
            }
            dismissPopups();
            kids = fresh();
            if (helpersLost) {
                recover(menuPageUrl);
                return;
            }
            reveal = "CLICK";
        }
        if (kids.isEmpty()) return;

        // 1) record all children
        List<List<String>> kidPaths = new ArrayList<>();
        List<String> sub = new ArrayList<>();
        for (Fresh f : kids) {
            while (sub.size() > f.level) sub.remove(sub.size() - 1);
            while (sub.size() < f.level) sub.add("");
            sub.add(f.text);

            List<String> path = new ArrayList<>(parentPath);
            path.addAll(sub);
            kidPaths.add(path);

            String key = navType + "||" + String.join(">", path);
            if (seenKeys.add(key)) {
                out.add(record(menuPageUrl, navType, path, reveal));
            }
        }
        try {
            page.evaluate("() => window.__ms && window.__ms.markSeen()");
        } catch (Exception ignored) {
            // page changed under us; the next probe will recover
        }

        // 2) go one level deeper for children that can open something themselves
        for (int k = 0; k < kids.size(); k++) {
            if (recovered) return;
            Fresh f = kids.get(k);
            boolean hasKidsListed = k + 1 < kids.size() && kids.get(k + 1).level > f.level;
            if (hasKidsListed) continue;
            if (!(f.popup || !f.realLink)) continue;
            probe(menuPageUrl, navType, kidPaths.get(k), f.id, f.realLink, f.popup,
                    f.popup, out, seenKeys);
        }
    }

    /** A click navigated away: go back, rebuild the DOM state and refresh element ids. */
    private void recover(String menuPageUrl) {
        try {
            page.navigate(menuPageUrl, new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
            waitIdle();
            waitForMenu();
            expandMenus();
            page.waitForTimeout(500);
            ensureHelpers();
            helpersLost = false;
            idByKey = new HashMap<>();
            for (Node n : baseline()) idByKey.put(n.key, n.id);
        } catch (Exception e) {
            System.out.println("WARNING: could not recover after navigation: " + e.getMessage());
        }
        recovered = true;
    }

    // ------------------------------------------------------- JS bridge (parse)

    private List<Node> baseline() {
        Object raw = page.evaluate("() => window.__ms.baseline()");
        List<Node> nodes = new ArrayList<>();
        idByKey = new HashMap<>();
        if (!(raw instanceof List<?>)) return nodes;

        for (Object obj : (List<?>) raw) {
            if (!(obj instanceof Map<?, ?>)) continue;
            Map<?, ?> m = (Map<?, ?>) obj;

            Node n = new Node();
            n.id = str(m.get("id"));
            n.navType = str(m.get("navType"));
            n.text = str(m.get("text"));
            n.level = num(m.get("level"));
            n.realLink = Boolean.TRUE.equals(m.get("realLink"));
            n.popup = Boolean.TRUE.equals(m.get("popup"));
            if (m.get("hierarchy") instanceof List<?>) {
                for (Object h : (List<?>) m.get("hierarchy")) n.path.add(clean(String.valueOf(h)));
            }
            if (n.text.isEmpty()) continue;
            if (n.path.isEmpty()) n.path.add(n.text);
            n.key = n.navType + "||" + String.join(">", n.path);
            idByKey.put(n.key, n.id);
            nodes.add(n);
        }
        return nodes;
    }

    private List<Fresh> fresh() {
        List<Fresh> list = new ArrayList<>();
        Object raw;
        try {
            raw = page.evaluate("() => window.__ms ? window.__ms.fresh() : '__LOST__'");
        } catch (Exception e) {
            helpersLost = true; // execution context destroyed: the page is navigating
            return list;
        }
        if ("__LOST__".equals(raw)) {
            helpersLost = true;
            return list;
        }
        if (!(raw instanceof List<?>)) return list;

        for (Object obj : (List<?>) raw) {
            if (!(obj instanceof Map<?, ?>)) continue;
            Map<?, ?> m = (Map<?, ?>) obj;

            Fresh f = new Fresh();
            f.id = str(m.get("id"));
            f.text = str(m.get("text"));
            f.level = num(m.get("level"));
            f.realLink = Boolean.TRUE.equals(m.get("realLink"));
            f.popup = Boolean.TRUE.equals(m.get("popup"));
            if (!f.text.isEmpty()) list.add(f);
        }
        return list;
    }

    private MenuRecord record(String menuPageUrl, String navType, List<String> rawPath, String revealedBy) {
        List<String> path = normalize(rawPath);
        String text = path.get(path.size() - 1);
        return new MenuRecord(menuPageUrl, navType,
                levelAt(path, 0), levelAt(path, 1), levelAt(path, 2), levelAt(path, 3),
                text, path.size() - 1, String.join(" > ", path), revealedBy);
    }

    /**
     * Cleans a menu path: removes blank levels and an entry that only repeats its parent's
     * text (e.g. "Employees > Employees"), so the Module never reappears in Child 1.
     */
    private List<String> normalize(List<String> raw) {
        List<String> path = new ArrayList<>();
        for (String part : raw) {
            String p = clean(part);
            if (p.isEmpty()) continue;
            if (!path.isEmpty() && path.get(path.size() - 1).equalsIgnoreCase(p)) continue;
            path.add(p);
        }
        return path.isEmpty() ? new ArrayList<>(raw) : path;
    }

    // ----------------------------------------------------------------- Excel

    /** Keeps one row per menu path: a parent that has children is represented by its children. */
    private List<MenuRecord> onlyLeaves(List<MenuRecord> allRows) {
        // drop rows that became identical after the path was cleaned
        Map<String, MenuRecord> unique = new LinkedHashMap<>();
        for (MenuRecord r : allRows) unique.putIfAbsent(r.navType + "||" + r.fullPath, r);
        List<MenuRecord> all = new ArrayList<>(unique.values());

        List<MenuRecord> leaves = new ArrayList<>();
        for (MenuRecord r : all) {
            boolean hasChild = false;
            for (MenuRecord o : all) {
                if (o != r && o.navType.equals(r.navType) && o.fullPath.startsWith(r.fullPath + " > ")) {
                    hasChild = true;
                    break;
                }
            }
            if (!hasChild) leaves.add(r);
        }
        return leaves;
    }

    private void saveWorkbook(List<MenuRecord> inventory) throws Exception {
        Files.createDirectories(Paths.get(OUTPUT_FILE).getParent());

        try (Workbook wb = new XSSFWorkbook(); FileOutputStream out = new FileOutputStream(OUTPUT_FILE)) {
            Sheet sheet = wb.createSheet("Menu Inventory");

            String[] headers = {"Nav Type", "Module", "Child 1", "Child 2", "Child 3"};

            CellStyle headerStyle = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 1;
            for (MenuRecord r : inventory) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(r.navType);
                row.createCell(1).setCellValue(r.module);
                row.createCell(2).setCellValue(r.child1);
                row.createCell(3).setCellValue(r.child2);
                row.createCell(4).setCellValue(r.child3);
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            wb.write(out);
        }
    }

    // ------------------------------------------------------------- utilities

    private String levelAt(List<String> levels, int idx) {
        return idx < levels.size() ? levels.get(idx) : "";
    }

    private String str(Object o) {
        return clean(o == null ? "" : String.valueOf(o));
    }

    private int num(Object o) {
        return o instanceof Number ? ((Number) o).intValue() : 0;
    }

    private String clean(String value) {
        return (value == null || "null".equals(value)) ? "" : value.replaceAll("\\s+", " ").trim();
    }

    // ------------------------------------------------------------ browser JS

    /** mode: "check" -> number of visible popups, "click" -> try to close them, "remove" -> delete them. */
    private static final String DISMISS_JS = """
            (mode) => {
                const clean = s => (s || '').replace(/\\s+/g, ' ').trim();

                const isVisible = el => {
                    const r = el.getBoundingClientRect();
                    if (r.width === 0 || r.height === 0) return false;
                    const st = getComputedStyle(el);
                    return st.display !== 'none' && st.visibility !== 'hidden' && st.opacity !== '0';
                };
                const isFixed = el => {
                    for (let p = el; p && p !== document.body; p = p.parentElement) {
                        if (getComputedStyle(p).position === 'fixed') return true;
                    }
                    return false;
                };

                const OVERLAY_SEL = '[role="dialog"], [role="alertdialog"], [aria-modal="true"], .modal, ' +
                    '.swal2-container, .swal-overlay, [class*="modal" i], [class*="popup" i], [class*="pop-up" i], ' +
                    '[class*="dialog" i], [class*="announcement" i], [class*="backdrop" i]';
                // never treat real menus as popups
                const MENU_AREA = 'nav, aside, [role="menu"], [role="menubar"], [class*="dropdown-menu" i]';

                const overlays = () => {
                    const list = Array.from(document.querySelectorAll(OVERLAY_SEL)).filter(el =>
                        isVisible(el) &&
                        !el.closest(MENU_AREA) &&
                        !el.querySelector('[role="menuitem"], [role="menu"]') &&
                        (el.matches('[role="dialog"], [role="alertdialog"], [aria-modal="true"]') || isFixed(el))
                    );
                    return list.filter(el => !list.some(o => o !== el && o.contains(el)));
                };

                const CLOSE_SEL = '[aria-label*="close" i], [aria-label*="dismiss" i], [title*="close" i], ' +
                    '[data-dismiss], [data-bs-dismiss], .btn-close, button.close, .close, [class*="close-btn" i], ' +
                    '[class*="modal-close" i], [class*="close-icon" i], [class*="btn-close" i]';
                const WORDS = ['close', 'skip', 'later', 'not now', 'no thanks', 'maybe later', 'dismiss',
                               'cancel', 'got it', 'ok', 'okay', 'done', '\u00d7', 'x', '\u2715'];

                const tryClose = ov => {
                    const x = Array.from(ov.querySelectorAll(CLOSE_SEL)).find(isVisible);
                    if (x) { x.click(); return true; }
                    const btns = Array.from(ov.querySelectorAll('button, a, [role="button"], input[type="button"]'))
                        .filter(isVisible);
                    for (const w of WORDS) {
                        const b = btns.find(b => clean(b.innerText || b.value || '').toLowerCase() === w);
                        if (b) { b.click(); return true; }
                    }
                    return false;
                };

                const list = overlays();
                if (mode === 'check') return list.length;

                if (mode === 'click') {
                    let n = 0;
                    list.forEach(ov => { if (tryClose(ov)) n++; });
                    return n;
                }

                if (mode === 'remove') {
                    list.forEach(ov => ov.remove());
                    document.querySelectorAll('.modal-backdrop, .swal2-container, .swal-overlay').forEach(e => e.remove());
                    document.body.classList.remove('modal-open');
                    document.body.style.overflow = '';
                    return list.length;
                }
                return 0;
            }
            """;

    /**
     * Installs window.__ms:
     *   baseline()  - tags + returns the static sidebar/header items (with hierarchy)
     *   fresh()     - returns visible menu text that was not there at baseline (dropdown children)
     *   markSeen()  - treats everything visible right now as already known
     *   release()   - forgets dropdown items that have closed again
     */
    private static final String HELPERS_JS = """
            () => {
                if (window.__ms) return true;

                const clean = s => (s || '').replace(/\\s+/g, ' ').trim();

                const SIDEBAR_SEL = 'aside, [class*="sidebar" i], [id*="sidebar" i], [class*="sidenav" i], [class*="side-nav" i]';
                const HEADER_SEL  = 'header, [role="banner"], [class*="navbar" i], [class*="topbar" i], [class*="top-bar" i]';
                const GROUP_SEL   = 'ul, ol, [role="group"], [role="menu"], [role="tree"]';
                const SKIP_TAGS = new Set(['SCRIPT', 'STYLE', 'SVG', 'PATH', 'I', 'NOSCRIPT', 'INPUT', 'TEXTAREA', 'SELECT', 'OPTION']);

                // language / locale switchers are never menu items
                const EXCLUDE_SEL = [
                    '[class*="language" i]', '[class*="lang-" i]', '[class*="lang_" i]', '[class*="-lang" i]',
                    '[class*="locale" i]', '[class*="i18n" i]',
                    '[id*="language" i]', '[id*="lang" i]', '[id*="locale" i]',
                    '[data-testid*="lang" i]', '[data-testid*="locale" i]',
                    '[aria-label*="language" i]', '[aria-label*="locale" i]',
                    '[hreflang]',
                    '[role="listbox"]', '[role="combobox"]', 'select',
                    // not navigation
                    '[class*="breadcrumb" i]', '[aria-label*="breadcrumb" i]',
                    '[class*="avatar" i]', '[class*="user-menu" i]', '[class*="profile-dropdown" i]',
                    '[class*="notification" i]', '[class*="search" i]', '[role="search"]',
                    '[class*="logo-" i]', '[class*="-logo" i]', '[class*="logo_" i]', '[class*="navbar-brand" i]'
                ].join(', ');

                // a menu entry must be clickable: a link/button/menu item, or any element showing a pointer cursor ...
                const INTERACTIVE_SEL = 'a, button, [role="menuitem"], [role="menuitemradio"], [role="treeitem"], ' +
                    '[role="button"], [role="tab"]';
                // ... that lives inside a navigation / menu / list container
                const MENU_CONTAINER_SEL = 'nav, [role="navigation"], [role="menu"], [role="menubar"], [role="tree"], ' +
                    'ul, ol, [class*="menu" i], [class*="dropdown" i], [class*="submenu" i]';

                // things that pop up after a click but are not menus
                const OVERLAY_SEL = '[role="dialog"], [role="alertdialog"], [aria-modal="true"], [role="tooltip"], ' +
                    '[class*="modal" i], [class*="toast" i], [class*="snackbar" i], [class*="notification" i]';

                const LANG_NAMES = new Set([
                    'english', 'spanish', 'espanol', 'español', 'french', 'francais', 'français', 'german', 'deutsch',
                    'portuguese', 'português', 'portugues', 'italian', 'italiano', 'russian', 'русский',
                    'arabic', 'العربية', 'hindi', 'हिन्दी', 'bengali', 'bangla', 'বাংলা',
                    'chinese', '中文', '简体中文', '繁體中文', 'japanese', '日本語', 'korean', '한국어',
                    'turkish', 'türkçe', 'vietnamese', 'tiếng việt', 'thai', 'ไทย',
                    'indonesian', 'bahasa indonesia', 'malay', 'bahasa melayu', 'urdu', 'اردو'
                ]);

                let counter = 0;

                const isVisible = el => {
                    const r = el.getBoundingClientRect();
                    if (r.width === 0 || r.height === 0) return false;
                    const s = getComputedStyle(el);
                    if (s.display === 'none' || s.visibility === 'hidden' || s.opacity === '0') return false;
                    return !el.closest('[aria-hidden="true"], [hidden]');
                };

                const ownText = el => clean(Array.from(el.childNodes)
                    .filter(n => n.nodeType === 3)
                    .map(n => n.textContent).join(' '));

                // returns the visible own text of el if el is a menu-text candidate, else null
                const candidate = (el, strict) => {
                    if (SKIP_TAGS.has(el.tagName.toUpperCase())) return null;
                    const cn = el.className && el.className.toString();
                    if (cn && /icon/i.test(cn)) return null;
                    if (el.closest(EXCLUDE_SEL)) return null;
                    const own = ownText(el);
                    if (!own || own.length > 80) return null;
                    if (LANG_NAMES.has(own.toLowerCase())) return null;
                    if (!el.closest(INTERACTIVE_SEL) && getComputedStyle(el).cursor !== 'pointer') return null;
                    if (strict && !el.closest(MENU_CONTAINER_SEL)) return null;
                    if (!isVisible(el)) return null;
                    return own;
                };

                const outermost = els => els.filter(el => !els.some(o => o !== el && o.contains(el)));

                const getRoots = () => {
                    const headerRoots = outermost(Array.from(document.querySelectorAll(HEADER_SEL)).filter(isVisible));
                    let sidebarRoots = outermost(
                        Array.from(document.querySelectorAll(SIDEBAR_SEL))
                            .filter(isVisible)
                            .filter(el => !el.closest(HEADER_SEL))
                    );
                    if (!sidebarRoots.length && !headerRoots.length) {
                        sidebarRoots = outermost(Array.from(document.querySelectorAll('nav, [role="navigation"]')).filter(isVisible));
                    }
                    return { headerRoots, sidebarRoots };
                };

                const POPUP_SEL = '[aria-haspopup]:not([aria-haspopup="false"]), [aria-expanded]';
                const CHEVRON_SEL = '[class*="chevron" i], [class*="caret" i], [class*="arrow" i], [class*="angle" i]';

                // can this element be opened (popup) and does it navigate (realLink)?
                const kind = el => {
                    const a = el.closest('a[href]');
                    const href = a ? a.getAttribute('href') : null;
                    const realLink = !!href && href !== '#' && !/^javascript:/i.test(href);
                    const ctl = el.closest('a, button, [role="button"], [role="menuitem"], li') || el;
                    const popup = ctl.matches(POPUP_SEL) || !!ctl.querySelector(POPUP_SEL) || !!ctl.querySelector(CHEVRON_SEL);
                    return { realLink, popup };
                };

                const itemsIn = (root, strict) => {
                    const items = [];
                    root.querySelectorAll('*').forEach(el => {
                        const t = candidate(el, strict);
                        if (t === null) return;
                        let depth = 0;
                        let p = el.parentElement;
                        while (p && p !== root) {
                            if (p.matches(GROUP_SEL)) depth++;
                            p = p.parentElement;
                        }
                        items.push({ el, text: t, depth });
                    });
                    return items;
                };

                const markSeen = () => {
                    document.querySelectorAll('*').forEach(el => {
                        if (candidate(el) !== null) el.setAttribute('data-ms-seen', '1');
                    });
                    return true;
                };

                const baseline = () => {
                    document.querySelectorAll('[data-ms-id], [data-ms-seen], [data-ms-dyn]').forEach(e => {
                        e.removeAttribute('data-ms-id');
                        e.removeAttribute('data-ms-seen');
                        e.removeAttribute('data-ms-dyn');
                    });

                    const { headerRoots, sidebarRoots } = getRoots();
                    const out = [];

                    const run = (roots, navType, strict) => {
                        const seen = new Set();
                        roots.forEach(root => {
                            const items = itemsIn(root, strict);
                            if (!items.length) return;
                            const minD = Math.min(...items.map(i => i.depth));
                            const stack = [];

                            items.forEach(it => {
                                const level = it.depth - minD;
                                stack.length = level;
                                stack[level] = it.text;
                                for (let i = 0; i < level; i++) if (!stack[i]) stack[i] = '';
                                const hierarchy = stack.slice(0, level + 1);

                                const key = navType + '||' + hierarchy.join('>');
                                if (seen.has(key)) return;
                                seen.add(key);

                                const id = 'ms' + (counter++);
                                it.el.setAttribute('data-ms-id', id);
                                const k = kind(it.el);
                                out.push({ id, navType, text: it.text, level, hierarchy,
                                           realLink: k.realLink, popup: k.popup });
                            });
                        });
                    };

                    run(sidebarRoots, 'SIDEBAR', true);
                    // sidebars built from plain divs: relax the container rule (never for the header)
                    if (!out.some(o => o.navType === 'SIDEBAR')) run(sidebarRoots, 'SIDEBAR', false);
                    run(headerRoots, 'HEADER', true);
                    markSeen();
                    return out;
                };

                const fresh = () => {
                    const found = [];
                    document.querySelectorAll('*').forEach(el => {
                        if (el.hasAttribute('data-ms-seen')) return;
                        const t = candidate(el);
                        if (t === null) return;
                        if (el.closest(OVERLAY_SEL)) return;
                        let d = 0;
                        let p = el.parentElement;
                        while (p && p !== document.body) {
                            if (p.matches(GROUP_SEL)) d++;
                            p = p.parentElement;
                        }
                        found.push({ el, text: t, d });
                    });

                    // a huge change is a page update, not a dropdown
                    if (!found.length || found.length > 60) return [];

                    const minD = Math.min(...found.map(f => f.d));
                    return found.map(f => {
                        const id = 'mf' + (counter++);
                        f.el.setAttribute('data-ms-id', id);
                        f.el.setAttribute('data-ms-dyn', '1');
                        const k = kind(f.el);
                        return { id, text: f.text, level: f.d - minD,
                                 realLink: k.realLink, popup: k.popup };
                    });
                };

                // forget dropdown items that closed again, so a re-opened/reused menu is seen as new
                const release = () => {
                    document.querySelectorAll('[data-ms-dyn]').forEach(el => {
                        if (!isVisible(el)) {
                            el.removeAttribute('data-ms-seen');
                            el.removeAttribute('data-ms-dyn');
                        }
                    });
                    return true;
                };

                window.__ms = { baseline, fresh, markSeen, release };
                return true;
            }
            """;
}