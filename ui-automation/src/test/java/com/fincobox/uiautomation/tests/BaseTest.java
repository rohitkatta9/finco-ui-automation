package com.fincobox.uiautomation.tests;

import com.fincobox.uiautomation.AutomationConfig;
import com.fincobox.uiautomation.InventoryLoader;
import com.fincobox.uiautomation.SelectorHelper;
import com.fincobox.uiautomation.config.ConfigManager;
import com.fincobox.uiautomation.driver.DriverManager;
import com.fincobox.uiautomation.pages.BasePage;
import com.fincobox.uiautomation.report.ExtentTestNGListener;
import com.fincobox.uiautomation.testconfig.TestCategoryFilterInterceptor;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Base for all page test classes. Uses ConfigManager for runtime config and DriverManager (ThreadLocal) for driver lifecycle.
 * Parallel-execution safe. Tests contain only intent and assertions; driver/config come from framework.
 * ExtentTestNGListener generates a formatted HTML report at target/extent-reports/extent-report.html (or REPORT_DIR).
 */
@Listeners({ExtentTestNGListener.class, TestCategoryFilterInterceptor.class})
public abstract class BaseTest {

    private static final Logger LOG = LoggerFactory.getLogger(BaseTest.class);

    private static volatile boolean defaultBaseUrlWarned;

    protected static final int WAIT_SECONDS = 15;

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected String baseUrl;
    protected AutomationConfig config;
    protected List<InventoryLoader.PageInventory> inventory;
    protected Path inventoryDir;
    protected ConfigManager configManager;

    @BeforeMethod
    public void setUp() throws Exception {
        configManager = ConfigManager.create();
        inventoryDir = configManager.getConfigDir();
        if (inventoryDir == null || !Files.exists(inventoryDir)) {
            throw new IllegalStateException("INVENTORY_DIR not found: " + inventoryDir);
        }

        config = configManager.getAutomationConfig();
        baseUrl = configManager.getBaseUrl();
        if (config.getPlatform().isWeb() && (baseUrl == null || baseUrl.isEmpty())) {
            baseUrl = configManager.getString("baseUrl", "https://www.uat-app.fincobox.com");
            if (!defaultBaseUrlWarned) {
                defaultBaseUrlWarned = true;
                LOG.warn("BASE_URL not set; using UAT {}. Set env BASE_URL or baseUrl in config to override.", baseUrl);
            }
        }

        boolean skipReachabilityCheck = configManager.getBoolean("SKIP_REACHABILITY_CHECK", false);
        if (config.getPlatform().isWeb() && !skipReachabilityCheck && !isReachable(baseUrl)) {
            throw new SkipException("App not reachable at " + baseUrl + ". Set SKIP_REACHABILITY_CHECK=true to run tests anyway (e.g. for UAT).");
        }

        inventory = InventoryLoader.loadInventory(inventoryDir, config.getPlatform());
        DriverManager.init(config, WAIT_SECONDS);
        driver = DriverManager.getDriver();
        wait = DriverManager.getWait();
    }

    /** Returns true if baseUrl is reachable (server responds; connection refused/timeout -> false). */
    private static boolean isReachable(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) return false;
        try {
            URL url = new URL(baseUrl.startsWith("http") ? baseUrl : "http://" + baseUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("HEAD");
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(2000);
            conn.getResponseCode();
            return true;
        } catch (Exception e) {
            LOG.debug("Reachability check failed for {}: {}", baseUrl, e.getMessage());
            return false;
        }
    }

    @AfterMethod
    public void tearDown() {
        DriverManager.quit();
    }

    /** Exposed for report listener to capture screenshot on failure. */
    public WebDriver getDriver() {
        return driver;
    }

    /** Resolve test types from system property test.types (e.g. "UI", "Functional", "UI,Functional"). Empty = no filter (use runAllElements logic). */
    protected static Set<String> getTestTypesFilter() {
        String prop = System.getProperty("test.types");
        if (prop == null || prop.isBlank()) return Set.of();
        return Arrays.stream(prop.split(",")).map(String::trim).filter(s -> !s.isBlank()).collect(Collectors.toSet());
    }

    /** Find page in inventory by route or pageId. */
    protected static InventoryLoader.PageInventory findPage(List<InventoryLoader.PageInventory> inventory, String route, String pageId) {
        for (InventoryLoader.PageInventory p : inventory) {
            if ((route != null && route.equals(p.route)) || (pageId != null && pageId.equals(p.pageId)))
                return p;
        }
        return null;
    }

    /**
     * Assert that all given elements (by inventory key) are visible on the page.
     * Use for scalable validation: pass a list of keys instead of one assert per element.
     *
     * @param page       the page object (must extend BasePage and have isDisplayedByKey)
     * @param elementKeys list of inventory element keys to check
     * @param pageDescription used in assertion message (e.g. "Login page")
     */
    protected void assertElementsVisible(BasePage page,
                                         List<String> elementKeys,
                                         String pageDescription) {
        for (String key : elementKeys) {
            org.testng.Assert.assertTrue(page.isDisplayedByKey(key),
                "[" + pageDescription + "] Element '" + key + "' should be visible.");
        }
    }

    /**
     * Assert all elements for a page from inventory. Respects -Dtest.types=UI|Functional|UI,Functional.
     * When test.types is set, only elements whose testType is in that set are asserted.
     * When not set: runAllElements true = all elements, false = Functional only.
     */
    protected void assertPageElements(String pageId, String route, boolean runAllElements) {
        InventoryLoader.PageInventory page = findPage(inventory, route, pageId);
        if (page == null) return;
        Set<String> typeFilter = getTestTypesFilter();
        List<InventoryLoader.ElementSpec> elements = page.elements;
        if (!typeFilter.isEmpty()) {
            elements = elements.stream()
                .filter(el -> el.testType != null && typeFilter.contains(el.testType))
                .toList();
        } else if (!runAllElements) {
            elements = elements.stream().filter(el -> "Functional".equalsIgnoreCase(el.testType)).toList();
        }
        for (InventoryLoader.ElementSpec el : elements) {
            try {
                By by = SelectorHelper.toBy(el.selector, config.getPlatform());
                WebElement we = wait.until(ExpectedConditions.presenceOfElementLocated(by));
                wait.until(ExpectedConditions.visibilityOf(we));
                boolean passed = "enabled".equalsIgnoreCase(el.expectedState) ? we.isEnabled() : we.isDisplayed();
                org.testng.Assert.assertTrue(passed, pageId + " - " + el.key + ": expected " + el.expectedState);
            } catch (Exception e) {
                throw new AssertionError(pageId + " - " + el.key + ": " + e.getMessage(), e);
            }
        }
    }
}
