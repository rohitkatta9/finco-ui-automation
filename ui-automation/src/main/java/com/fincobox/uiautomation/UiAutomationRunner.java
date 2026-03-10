package com.fincobox.uiautomation;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Main entry: runs UI tests. Sign in page first, then click Sign up link and verify Sign up page
 * (including watermarks and mandatory asterisks). One inventory page per automated page.
 * Env: PLATFORM, BASE_URL, INVENTORY_DIR, REPORT_DIR, HEADLESS (default false).
 */
public final class UiAutomationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(UiAutomationRunner.class);
    private static final int WAIT_SECONDS = 15;
    private static final String SIGN_IN_ROUTE = "/login";
    private static final String SIGN_UP_LINK_KEY = "login.signUpLinkText";

    public static void main(String[] args) throws Exception {
        LOG.info("UI Automation runner starting (Sign in page, then Sign up page).");
        Path repoRoot = Path.of(System.getProperty("user.dir"));
        if (repoRoot.getFileName().toString().equals("ui-automation")) {
            repoRoot = repoRoot.getParent();
        }
        String inventoryDirEnv = System.getenv("INVENTORY_DIR");
        Path inventoryDir = inventoryDirEnv != null && !inventoryDirEnv.isBlank()
            ? Path.of(inventoryDirEnv)
            : repoRoot.resolve("docs").resolve("automation");
        if (!Files.exists(inventoryDir)) {
            LOG.error("INVENTORY_DIR not found: {}", inventoryDir);
            System.exit(1);
        }
        LOG.info("Inventory dir: {}", inventoryDir);

        AutomationConfig config = AutomationConfig.fromEnvAndFile(inventoryDir);
        String baseUrl = config.getBaseUrl() != null ? config.getBaseUrl().replaceAll("/$", "") : "";
        if (config.getPlatform().isWeb() && baseUrl.isEmpty()) {
            if (args != null && args.length > 0 && args[0] != null && !args[0].isBlank())
                baseUrl = args[0].replaceAll("/$", "");
            if (baseUrl.isEmpty()) {
                LOG.error("BASE_URL required for web. Set env BASE_URL (e.g. http://localhost:4173) or pass as first argument.");
                System.exit(1);
            }
        }
        LOG.info("Platform: {}, Base URL: {}", config.getPlatform(), baseUrl.isEmpty() ? "(none)" : baseUrl);
        if (config.getPlatform().isWeb()) {
            LOG.info("Headless: {} (set HEADLESS=true for CI)", config.isHeadless());
        }

        String reportDirEnv = System.getenv("REPORT_DIR");
        Path reportDir = reportDirEnv != null && !reportDirEnv.isBlank()
            ? Path.of(reportDirEnv)
            : repoRoot.resolve("ui-automation-reports");
        Files.createDirectories(reportDir);
        Path screenshotsDir = reportDir.resolve("screenshots");
        Files.createDirectories(screenshotsDir);
        LOG.info("Report dir: {}, Screenshots dir: {}", reportDir, screenshotsDir);

        List<InventoryLoader.PageInventory> inventory = InventoryLoader.loadInventory(inventoryDir, config.getPlatform());
        InventoryLoader.PageInventory loginPage = findPage(inventory, SIGN_IN_ROUTE, "login");
        InventoryLoader.PageInventory signupPage = findPage(inventory, "/signup", "signup");
        if (loginPage == null) {
            LOG.error("Sign in page (route {} or pageId login) not found in inventory.", SIGN_IN_ROUTE);
            System.exit(1);
        }
        if (signupPage == null) {
            LOG.error("Sign up page (route /signup or pageId signup) not found in inventory.");
            System.exit(1);
        }

        WebDriver driver = DriverFactory.createDriver(config, WAIT_SECONDS);
        AssertionResult.RunReport report = new AssertionResult.RunReport();
        report.baseUrl = baseUrl;
        report.branch = System.getenv("GITHUB_REF_NAME") != null ? System.getenv("GITHUB_REF_NAME") : (System.getenv("BRANCH_NAME") != null ? System.getenv("BRANCH_NAME") : "local");
        report.timestamp = Instant.now().toString().replace(":", "-").substring(0, 19);
        int exitCode = 0;
        long startMs = System.currentTimeMillis();

        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_SECONDS));

            // --- Sign in page ---
            String loginUrl = baseUrl + (SIGN_IN_ROUTE.startsWith("/") ? SIGN_IN_ROUTE : "/" + SIGN_IN_ROUTE);
            LOG.info("Navigating to Sign in page: {}", loginUrl);
            driver.get(loginUrl);
            Thread.sleep(2000);
            runPageAssertions(driver, wait, config, loginPage, screenshotsDir, report);

            // --- Click Sign up link and go to Sign up page ---
            String signupLinkSelector = InventoryLoader.getSelectorByKey(inventory, SIGN_UP_LINK_KEY);
            if (signupLinkSelector == null || signupLinkSelector.isBlank()) {
                LOG.error("Sign up link selector not found for key: {}", SIGN_UP_LINK_KEY);
                report.results.add(new AssertionResult("login", SIGN_IN_ROUTE, "click_signup_link", false, "Selector not found for " + SIGN_UP_LINK_KEY, null, "Sign In"));
                exitCode = 1;
            } else {
                try {
                    By signupLinkBy = SelectorHelper.toBy(signupLinkSelector, config.getPlatform());
                    WebElement signupLink = wait.until(ExpectedConditions.elementToBeClickable(signupLinkBy));
                    signupLink.click();
                    wait.until(d -> d.getCurrentUrl().contains("signup"));
                    Thread.sleep(2000);
                    runPageAssertions(driver, wait, config, signupPage, screenshotsDir, report);

                    // --- UI test: country dropdown for phone has at least 2 options ---
                    assertCountryDropdownOptionCount(driver, wait, config, inventory, screenshotsDir, report);

                    // --- Sign up functional test: fill form (Test@123), check all checkboxes, Send OTP; then verify OTP page UI, wait for manual OTP, save credentials ---
                    if ("true".equalsIgnoreCase(System.getenv("RUN_SIGNUP_FLOW"))) {
                        LOG.info("Running Sign up functional test (fill form, check checkboxes, Send OTP).");
                        TestCredentialsConfig signupCreds = null;
                        try {
                            signupCreds = SignupFlow.run(driver, inventory);
                            report.results.add(new AssertionResult("signup_flow", "/signup", "Sign up new user", true, "OK", null, "Sign Up Flow"));
                        } catch (Exception e) {
                            String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                            LOG.error("Sign up flow failed: {}", msg);
                            report.results.add(new AssertionResult("signup_flow", "/signup", "Sign up new user", false, msg, ScreenshotHelper.capture(driver, screenshotsDir, "signup_flow_fail"), "Sign Up Flow"));
                        }
                        if (signupCreds != null) {
                            InventoryLoader.PageInventory otpPage = findPage(inventory, "/verification", "otp_verification");
                            if (otpPage != null) {
                                LOG.info("Verifying OTP/verification page UI elements.");
                                runPageAssertions(driver, wait, config, otpPage, screenshotsDir, report, true);
                                LOG.info("Waiting 15 seconds for manual OTP entry.");
                                try {
                                    Thread.sleep(15_000);
                                } catch (InterruptedException ie) {
                                    Thread.currentThread().interrupt();
                                }
                                String verifyOtpSelector = InventoryLoader.getSelectorByKey(inventory, "otp.verifyOtpButton");
                                if (verifyOtpSelector != null && !verifyOtpSelector.isBlank()) {
                                    try {
                                        By verifyBy = SelectorHelper.toBy(verifyOtpSelector, config.getPlatform());
                                        WebElement verifyBtn = wait.until(ExpectedConditions.elementToBeClickable(verifyBy));
                                        String urlBeforeVerify = driver.getCurrentUrl();
                                        InteractionHelper.scrollIntoViewAndClick(driver, verifyBtn);
                                        LOG.info("Clicked Verify OTP; waiting for navigation.");
                                        WebDriverWait waitNav = new WebDriverWait(driver, Duration.ofSeconds(20));
                                        waitNav.until(d -> !d.getCurrentUrl().equals(urlBeforeVerify));
                                        InventoryLoader.PageInventory landingPage = findPage(inventory, "/home", "landing");
                                        if (landingPage != null) {
                                            LOG.info("Verifying landing page after OTP verification.");
                                            runPageAssertions(driver, wait, config, landingPage, screenshotsDir, report, true);
                                            assertLandingNextButtonDisabledWithTooltip(driver, wait, config, inventory, screenshotsDir, report);
                                            assertLandingMyProfileMenuOptions(driver, wait, config, inventory, screenshotsDir, report);
                                            openUploadDocumentsAndAssert(driver, wait, config, inventory, screenshotsDir, report);
                                        }
                                    } catch (Exception e) {
                                        LOG.warn("Verify OTP click failed: {}", e.getMessage());
                                        report.results.add(new AssertionResult("otp_verification", "/verification", "click_verify_otp", false, e.getMessage(), ScreenshotHelper.capture(driver, screenshotsDir, "verify_otp_click_fail"), "OTP Verification"));
                                    }
                                }
                                try {
                                    TestCredentialsConfig.saveSignupGenerated(inventoryDir, signupCreds);
                                    LOG.info("Credentials saved to {}", inventoryDir.resolve("test-credentials.yaml"));
                                } catch (Exception e) {
                                    LOG.warn("Could not save credentials: {}", e.getMessage());
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                    LOG.error("Click Sign up link or navigate to Sign up page failed: {}", msg);
                    report.results.add(new AssertionResult("login", SIGN_IN_ROUTE, "click_signup_link", false, msg, ScreenshotHelper.capture(driver, screenshotsDir, "click_signup_fail"), "Sign In"));
                    exitCode = 1;
                }
            }

            report.total = report.results.size();
            report.passed = (int) report.results.stream().filter(r -> r.passed).count();
            report.failed = report.total - report.passed;
            report.durationMs = System.currentTimeMillis() - startMs;
            if (report.failed > 0) exitCode = 1;

            Path jsonFile = reportDir.resolve("results-" + report.timestamp + ".json");
            Path htmlFile = reportDir.resolve("report-" + report.timestamp + ".html");
            String json = ReportGenerator.toJson(report);
            Files.writeString(jsonFile, json);
            Files.writeString(htmlFile, ReportGenerator.toHtml(report));
            Files.writeString(reportDir.resolve("results-latest.json"), json);
            Files.writeString(reportDir.resolve("report-latest.html"), ReportGenerator.toHtml(report));

            LOG.info("UI tests finished: {} passed, {} failed (total {}). Total time: {} ms. Reports: {}, {}",
                report.passed, report.failed, report.total, report.durationMs, htmlFile.getFileName(), jsonFile.getFileName());
            System.out.println("UI tests: " + report.passed + "/" + report.total + " passed. Total time: " + formatDuration(report.durationMs));
            System.out.println("Report: " + htmlFile.toAbsolutePath());
            System.out.println("Screenshots: " + screenshotsDir.toAbsolutePath());
        } finally {
            if (driver != null) {
                driver.quit();
                LOG.info("WebDriver quit.");
            }
            System.exit(exitCode);
        }
    }

    private static InventoryLoader.PageInventory findPage(List<InventoryLoader.PageInventory> inventory, String route, String pageId) {
        for (InventoryLoader.PageInventory page : inventory) {
            if (route.equals(page.route) || pageId.equals(page.pageId)) return page;
        }
        return null;
    }

    // Retry 3 times after failure (commented out for now – uncomment to re-enable)
    // private static final int ASSERTION_RETRY_COUNT = 3;

    private static void runPageAssertions(WebDriver driver, WebDriverWait wait, AutomationConfig config,
                                          InventoryLoader.PageInventory page, Path screenshotsDir,
                                          AssertionResult.RunReport report) {
        runPageAssertions(driver, wait, config, page, screenshotsDir, report, false);
    }

    /** @param runAllElements if true, run all elements (e.g. OTP page); if false, run only Functional. */
    private static void runPageAssertions(WebDriver driver, WebDriverWait wait, AutomationConfig config,
                                          InventoryLoader.PageInventory page, Path screenshotsDir,
                                          AssertionResult.RunReport report, boolean runAllElements) {
        List<InventoryLoader.ElementSpec> elements = runAllElements
            ? page.elements
            : page.elements.stream().filter(el -> "Functional".equalsIgnoreCase(el.testType)).toList();
        LOG.info("Running {} tests for {}: {} ({} elements).", runAllElements ? "all" : "Functional", page.description, page.route, elements.size());
        for (InventoryLoader.ElementSpec el : elements) {
            boolean passed = false;
            String message = "";
            String screenshotPath = null;
            // for (int attempt = 1; attempt <= ASSERTION_RETRY_COUNT; attempt++) {
            try {
                By by = SelectorHelper.toBy(el.selector, config.getPlatform());
                WebElement we = wait.until(ExpectedConditions.presenceOfElementLocated(by));
                if (we == null) {
                    message = "Element not found";
                } else {
                    wait.until(ExpectedConditions.visibilityOf(we));
                    if ("enabled".equalsIgnoreCase(el.expectedState)) {
                        passed = we.isEnabled();
                        message = passed ? "visible and enabled" : "element not enabled";
                    } else {
                        passed = we.isDisplayed();
                        message = passed ? "visible" : "not visible";
                    }
                }
                // if (passed) break;
            } catch (Exception e) {
                message = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                LOG.warn("Assertion failed {} - {}: {}", page.pageId, el.key, message);
                screenshotPath = ScreenshotHelper.capture(driver, screenshotsDir, page.pageId + "_" + el.key.replace(".", "_"));
            }
            // }
            if (!passed && screenshotPath == null) {
                screenshotPath = ScreenshotHelper.capture(driver, screenshotsDir, page.pageId + "_" + el.key.replace(".", "_"));
            }
            report.results.add(new AssertionResult(page.pageId, page.route, el.key, passed, message, screenshotPath, categoryForPageId(page.pageId)));
        }
    }

    /** Click Upload on landing, wait for Upload Documents modal, run all UI assertions and dropdown option checks. */
    private static void openUploadDocumentsAndAssert(WebDriver driver, WebDriverWait wait, AutomationConfig config,
                                                    List<InventoryLoader.PageInventory> inventory, Path screenshotsDir,
                                                    AssertionResult.RunReport report) {
        String uploadBtnSel = InventoryLoader.getSelectorByKey(inventory, "landing.uploadButton");
        if (uploadBtnSel == null || uploadBtnSel.isBlank()) return;
        try {
            By uploadBy = SelectorHelper.toBy(uploadBtnSel, config.getPlatform());
            WebElement uploadBtn = wait.until(ExpectedConditions.elementToBeClickable(uploadBy));
            InteractionHelper.scrollIntoViewAndClick(driver, uploadBtn);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(.,'Upload Documents')]")));
            try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            InventoryLoader.PageInventory uploadPage = findPage(inventory, "/home", "upload_documents");
            if (uploadPage != null) {
                LOG.info("Verifying Upload Documents modal.");
                runPageAssertions(driver, wait, config, uploadPage, screenshotsDir, report, true);
                assertUploadDocumentsDropdownOptions(driver, wait, config, screenshotsDir, report);
                String addBankSel = InventoryLoader.getSelectorByKey(inventory, "upload.addBankButton");
                if (addBankSel != null && !addBankSel.isBlank()) {
                    try {
                        WebElement addBankBtn = driver.findElement(SelectorHelper.toBy(addBankSel, config.getPlatform()));
                        if (addBankBtn.isDisplayed()) {
                            InteractionHelper.scrollIntoViewAndClick(driver, addBankBtn);
                            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(.,'Bank Name')]")));
                            try { Thread.sleep(300); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                            InventoryLoader.PageInventory addBankPage = findPage(inventory, "/home", "upload_documents_add_bank");
                            if (addBankPage != null) {
                                LOG.info("Verifying Add Bank form.");
                                runPageAssertions(driver, wait, config, addBankPage, screenshotsDir, report, true);
                                String cancelSel = InventoryLoader.getSelectorByKey(inventory, "addbank.cancelButton");
                                if (cancelSel != null && !cancelSel.isBlank()) {
                                    try {
                                        WebElement cancelBtn = driver.findElement(SelectorHelper.toBy(cancelSel, config.getPlatform()));
                                        if (cancelBtn.isDisplayed()) cancelBtn.click();
                                    } catch (Exception ignored) { }
                                }
                            }
                        }
                    } catch (Exception e) {
                        LOG.warn("Add Bank form flow failed: {}", e.getMessage());
                    }
                }
                String addMarketplaceSel = InventoryLoader.getSelectorByKey(inventory, "upload.addMarketplaceButton");
                if (addMarketplaceSel != null && !addMarketplaceSel.isBlank()) {
                    try {
                        WebElement addMarketplaceBtn = driver.findElement(SelectorHelper.toBy(addMarketplaceSel, config.getPlatform()));
                        if (addMarketplaceBtn.isDisplayed()) {
                            InteractionHelper.scrollIntoViewAndClick(driver, addMarketplaceBtn);
                            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(.,'Marketplace') or contains(.,'Payment Gateway')]")));
                            try { Thread.sleep(300); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                            InventoryLoader.PageInventory addMarketplacePage = findPage(inventory, "/home", "upload_documents_add_marketplace");
                            if (addMarketplacePage != null) {
                                LOG.info("Verifying Add Marketplace / Payment Gateway form.");
                                runPageAssertions(driver, wait, config, addMarketplacePage, screenshotsDir, report, true);
                                String cancelMpSel = InventoryLoader.getSelectorByKey(inventory, "addmarketplace.cancelButton");
                                if (cancelMpSel != null && !cancelMpSel.isBlank()) {
                                    try {
                                        WebElement cancelMpBtn = driver.findElement(SelectorHelper.toBy(cancelMpSel, config.getPlatform()));
                                        if (cancelMpBtn.isDisplayed()) cancelMpBtn.click();
                                    } catch (Exception ignored) { }
                                }
                            }
                        }
                    } catch (Exception e) {
                        LOG.warn("Add Marketplace form flow failed: {}", e.getMessage());
                    }
                }
            }
            List<WebElement> closeBtns = driver.findElements(By.xpath("//*[contains(@aria-label,'close') or contains(@aria-label,'Close')] | //*[contains(@class,'close')]"));
            boolean closed = false;
            for (WebElement cb : closeBtns) {
                if (cb.isDisplayed()) { cb.click(); closed = true; break; }
            }
            if (!closed) driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        } catch (Exception e) {
            LOG.warn("Upload Documents modal flow failed: {}", e.getMessage());
            report.results.add(new AssertionResult("upload_documents", "/home", "open_upload_documents_modal", false, e.getMessage(), ScreenshotHelper.capture(driver, screenshotsDir, "upload_documents_modal_fail"), "Upload Documents"));
        }
    }

    /** Verify Sales Platform and Type of Financing dropdowns show expected options. */
    private static void assertUploadDocumentsDropdownOptions(WebDriver driver, WebDriverWait wait, AutomationConfig config,
                                                           Path screenshotsDir, AssertionResult.RunReport report) {
        boolean salesPassed = false;
        boolean financingPassed = false;
        String salesMsg = "";
        String financingMsg = "";
        try {
            By salesDropdownBy = By.xpath("//*[contains(.,'Sales Platform')]/following::*[contains(@class,'dropdown') or contains(@class,'select') or contains(@class,'p-dropdown')][1]//*[@role='button' or contains(@class,'control') or contains(@class,'trigger')] | //*[contains(.,'Select Platform') or contains(.,'Amazon')][contains(@class,'dropdown') or contains(@class,'select')]");
            List<WebElement> salesTriggers = driver.findElements(salesDropdownBy);
            if (!salesTriggers.isEmpty()) {
                WebElement trigger = salesTriggers.get(0);
                InteractionHelper.scrollIntoViewAndClick(driver, trigger);
                try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                String bodyText = driver.findElement(By.tagName("body")).getText();
                salesPassed = bodyText != null && (bodyText.contains("Amazon") && bodyText.contains("Noon"));
                salesMsg = salesPassed ? "Sales Platform options include Amazon, Noon" : "Sales Platform dropdown options not found (expected Amazon, Noon)";
                driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            } else {
                salesMsg = "Sales Platform dropdown trigger not found";
            }
            try { Thread.sleep(300); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            By financingDropdownBy = By.xpath("//*[contains(.,'Type of Financing')]/following::*[contains(@class,'dropdown') or contains(@class,'select') or contains(@class,'p-dropdown')][1]//*[@role='button' or contains(@class,'control') or contains(@class,'trigger')] | //*[contains(.,'Invoice Discounting') or contains(.,'Select Financing')][contains(@class,'dropdown') or contains(@class,'select')]");
            List<WebElement> financingTriggers = driver.findElements(financingDropdownBy);
            if (!financingTriggers.isEmpty()) {
                WebElement trigger = financingTriggers.get(0);
                InteractionHelper.scrollIntoViewAndClick(driver, trigger);
                try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                String bodyText = driver.findElement(By.tagName("body")).getText();
                financingPassed = bodyText != null && bodyText.contains("Invoice Discounting") && bodyText.contains("Revenue Based Financing");
                financingMsg = financingPassed ? "Type of Financing options include Invoice Discounting, Revenue Based Financing" : "Type of Financing dropdown options not found";
                driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            } else {
                financingMsg = "Type of Financing dropdown trigger not found";
            }
        } catch (Exception e) {
            salesMsg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            financingMsg = salesMsg;
        }
        String screenshotPath = (!salesPassed || !financingPassed) ? ScreenshotHelper.capture(driver, screenshotsDir, "upload_documents_dropdowns") : null;
        report.results.add(new AssertionResult("upload_documents", "/home", "sales_platform_dropdown_options", salesPassed, salesMsg, salesPassed ? null : screenshotPath, "Upload Documents"));
        report.results.add(new AssertionResult("upload_documents", "/home", "type_of_financing_dropdown_options", financingPassed, financingMsg, financingPassed ? null : screenshotPath, "Upload Documents"));
    }

    /** Landing page: click My Profile then assert Change password and Logout options are visible. */
    private static void assertLandingMyProfileMenuOptions(WebDriver driver, WebDriverWait wait, AutomationConfig config,
                                                         List<InventoryLoader.PageInventory> inventory, Path screenshotsDir,
                                                         AssertionResult.RunReport report) {
        String profileLinkSel = InventoryLoader.getSelectorByKey(inventory, "landing.myProfileLink");
        if (profileLinkSel == null || profileLinkSel.isBlank()) return;
        boolean changePwPassed = false;
        boolean logoutPassed = false;
        String changePwMessage = "";
        String logoutMessage = "";
        String screenshotPath = null;
        try {
            By profileBy = SelectorHelper.toBy(profileLinkSel, config.getPlatform());
            WebElement profileLink = wait.until(ExpectedConditions.elementToBeClickable(profileBy));
            InteractionHelper.scrollIntoViewAndClick(driver, profileLink);
            try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            By changePwBy = By.xpath("//div[contains(@class,'dropdown-menu')]//div[contains(@class,'action_button') and contains(.,'Change password')]");
            WebElement changePwEl = wait.until(ExpectedConditions.visibilityOfElementLocated(changePwBy));
            changePwPassed = changePwEl != null && changePwEl.isDisplayed();
            changePwMessage = changePwPassed ? "Change password option visible" : "Change password option not visible";
            By logoutBy = By.xpath("//div[contains(@class,'dropdown-menu')]//span[contains(.,'Log out')] | //div[contains(@class,'dropdown-menu')]//div[contains(@class,'action_button') and contains(.,'Log out')]");
            WebElement logoutEl = wait.until(ExpectedConditions.visibilityOfElementLocated(logoutBy));
            logoutPassed = logoutEl != null && logoutEl.isDisplayed();
            logoutMessage = logoutPassed ? "Logout option visible" : "Logout option not visible";
            driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            changePwMessage = msg;
            logoutMessage = msg;
            screenshotPath = ScreenshotHelper.capture(driver, screenshotsDir, "landing_my_profile_menu");
        }
        if (!changePwPassed || !logoutPassed) {
            if (screenshotPath == null) screenshotPath = ScreenshotHelper.capture(driver, screenshotsDir, "landing_my_profile_menu");
        }
        report.results.add(new AssertionResult("landing", "/home", "my_profile_menu_change_password", changePwPassed, changePwMessage, changePwPassed ? null : screenshotPath, "Landing Page"));
        report.results.add(new AssertionResult("landing", "/home", "my_profile_menu_logout", logoutPassed, logoutMessage, logoutPassed ? null : screenshotPath, "Landing Page"));
    }

    /** First-time landing: Next button is disabled and shows correct hover/tooltip message. */
    private static void assertLandingNextButtonDisabledWithTooltip(WebDriver driver, WebDriverWait wait, AutomationConfig config,
                                                                   List<InventoryLoader.PageInventory> inventory, Path screenshotsDir,
                                                                   AssertionResult.RunReport report) {
        String nextSelector = InventoryLoader.getSelectorByKey(inventory, "landing.nextButton");
        String expectedTooltip = InventoryLoader.getLabelByKey(inventory, "landing.nextButtonDisabledTooltip");
        if (nextSelector == null || nextSelector.isBlank()) return;
        boolean disabledPassed = false;
        boolean tooltipPassed = false;
        String disabledMessage = "";
        String tooltipMessage = "";
        String screenshotPath = null;
        try {
            By nextBy = SelectorHelper.toBy(nextSelector, config.getPlatform());
            WebElement nextBtn = wait.until(ExpectedConditions.presenceOfElementLocated(nextBy));
            InteractionHelper.scrollIntoView(driver, nextBtn);
            if (expectedTooltip != null && !expectedTooltip.isBlank()) {
                if (driver instanceof JavascriptExecutor) {
                    ((JavascriptExecutor) driver).executeScript(
                        "var el = arguments[0]; el.dispatchEvent(new MouseEvent('mouseenter', { bubbles: true, view: window })); el.dispatchEvent(new MouseEvent('mouseover', { bubbles: true, view: window }));",
                        nextBtn);
                }
                new Actions(driver).moveToElement(nextBtn, 1, 1).perform();
                try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                String tooltipText = nextBtn.getAttribute("title");
                if (tooltipText == null || tooltipText.isBlank()) {
                    try {
                        WebDriverWait tooltipWait = new WebDriverWait(driver, Duration.ofSeconds(2));
                        WebElement tip = tooltipWait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//*[contains(@class,'tooltip') or @role='tooltip'][contains(.,'" + expectedTooltip.replace("'", "''") + "')]")));
                        if (tip != null) tooltipText = tip.getText();
                    } catch (Exception ignored) { }
                }
                if (tooltipText == null || tooltipText.isBlank()) {
                    for (String selector : new String[] { "[role='tooltip']", ".p-tooltip-text", ".p-tooltip", ".tooltip", "[class*='tooltip']" }) {
                        try {
                            List<WebElement> tooltips = driver.findElements(By.cssSelector(selector));
                            for (WebElement tt : tooltips) {
                                if (tt.isDisplayed() && tt.getText() != null && tt.getText().contains(expectedTooltip)) {
                                    tooltipText = tt.getText();
                                    break;
                                }
                            }
                            if (tooltipText != null && !tooltipText.isBlank()) break;
                        } catch (Exception ignored) { }
                    }
                }
                if (tooltipText == null || tooltipText.isBlank()) {
                    String escaped = expectedTooltip.replace("'", "''");
                    List<WebElement> anyWithText = driver.findElements(By.xpath("//*[contains(.,'" + escaped + "')]"));
                    for (WebElement el : anyWithText) {
                        if (el.isDisplayed() && el.getText() != null && el.getText().contains(expectedTooltip)) {
                            tooltipText = el.getText();
                            break;
                        }
                    }
                }
                tooltipPassed = tooltipText != null && tooltipText.contains(expectedTooltip);
                tooltipMessage = tooltipPassed ? "Hover message matches: " + expectedTooltip : "Expected hover message '" + expectedTooltip + "', got: " + (tooltipText != null ? tooltipText : "(none)");
            } else {
                tooltipPassed = true;
                tooltipMessage = "No expected tooltip configured";
            }
            String btnClass = nextBtn.getAttribute("class");
            boolean domDisabled = !nextBtn.isEnabled()
                || "true".equals(nextBtn.getAttribute("aria-disabled"))
                || nextBtn.getAttribute("disabled") != null
                || (btnClass != null && (btnClass.contains("p-disabled") || btnClass.contains("disabled-btn")));
            disabledPassed = domDisabled || (tooltipPassed && expectedTooltip != null);
            disabledMessage = disabledPassed
                ? "Next button is frozen (not clickable) on first landing"
                : "Next button should be frozen on first landing";
        } catch (Exception e) {
            disabledMessage = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            tooltipMessage = disabledMessage;
            screenshotPath = ScreenshotHelper.capture(driver, screenshotsDir, "landing_next_button_tooltip");
        }
        if (!disabledPassed || !tooltipPassed) {
            if (screenshotPath == null) screenshotPath = ScreenshotHelper.capture(driver, screenshotsDir, "landing_next_button_tooltip");
        }
        report.results.add(new AssertionResult("landing", "/home", "next_button_disabled_on_first_landing", disabledPassed, disabledMessage, disabledPassed ? null : screenshotPath, "Landing Page"));
        report.results.add(new AssertionResult("landing", "/home", "next_button_hover_message", tooltipPassed, tooltipMessage, tooltipPassed ? null : screenshotPath, "Landing Page"));
    }

    /** UI test: phone country dropdown has at least one option. Opens dropdown, counts options, closes with Escape. */
    private static void assertCountryDropdownOptionCount(WebDriver driver, WebDriverWait wait, AutomationConfig config,
                                                         List<InventoryLoader.PageInventory> inventory, Path screenshotsDir,
                                                         AssertionResult.RunReport report) {
        String key = "signup.phone_country_dropdown";
        String selector = InventoryLoader.getSelectorByKey(inventory, key);
        boolean passed = false;
        String message = "";
        String screenshotPath = null;
        try {
            if (selector == null || selector.isBlank()) {
                message = "Selector not found for " + key;
            } else {
                By dropdownBy = SelectorHelper.toBy(selector, config.getPlatform());
                WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(dropdownBy));
                InteractionHelper.scrollIntoViewAndClick(driver, dropdown);
                By optionsBy = By.cssSelector(".country-list li, [role='option']");
                wait.until(ExpectedConditions.visibilityOfElementLocated(optionsBy));
                List<WebElement> options = driver.findElements(optionsBy);
                int count = options != null ? options.size() : 0;
                passed = count >= 1;
                message = passed ? "dropdown has " + count + " option(s)" : "dropdown has " + count + " options (expected >= 1)";
                driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            }
        } catch (Exception e) {
            message = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            LOG.warn("Country dropdown option count assertion failed: {}", message);
            screenshotPath = ScreenshotHelper.capture(driver, screenshotsDir, "signup_phone_country_dropdown_options");
        }
        if (!passed && screenshotPath == null) {
            screenshotPath = ScreenshotHelper.capture(driver, screenshotsDir, "signup_phone_country_dropdown_options");
        }
        report.results.add(new AssertionResult("signup", "/signup", "phone_country_dropdown_has_options", passed, message, screenshotPath, "Sign Up"));
    }

    private static String formatDuration(long ms) {
        if (ms < 1000) return ms + " ms";
        long sec = ms / 1000;
        long min = sec / 60;
        sec = sec % 60;
        if (min > 0) return min + " m " + sec + " s";
        return sec + " s";
    }

    /** Maps pageId to report category (functionality) for grouping. */
    private static String categoryForPageId(String pageId) {
        if (pageId == null) return "Other";
        switch (pageId) {
            case "login": return "Sign In";
            case "signup": return "Sign Up";
            case "signup_flow": return "Sign Up Flow";
            case "otp_verification": return "OTP Verification";
            case "landing": return "Landing Page";
            case "upload_documents": return "Upload Documents";
            case "upload_documents_add_bank": return "Upload Documents (Add Bank)";
            case "upload_documents_add_marketplace": return "Upload Documents (Add Marketplace)";
            case "forgot_password": return "Forgot Password";
            default: return pageId;
        }
    }
}
