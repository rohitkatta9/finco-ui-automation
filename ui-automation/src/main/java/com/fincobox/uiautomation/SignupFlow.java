package com.fincobox.uiautomation;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

/**
 * Functional test: fill signup form (password Test@123), check all three checkboxes,
 * click Send OTP, wait for OTP/verification page. Caller verifies OTP page UI and waits for manual OTP.
 * Email format: rohitbarq+&lt;10 digits&gt;@gmail.com.
 */
public final class SignupFlow {

    private static final Logger LOG = LoggerFactory.getLogger(SignupFlow.class);
    private static final String EMAIL_PREFIX = "rohitbarq+";
    private static final String EMAIL_SUFFIX = "@gmail.com";
    private static final String SIGNUP_PASSWORD = "Test@123";
    private static final int WAIT_SECONDS = 15;

    /**
     * Run signup flow (assumes driver is already on /signup). Fills form, checks checkboxes, clicks Send OTP,
     * waits for OTP/verification page. Returns credentials for caller to save after OTP page verification and manual OTP entry.
     */
    public static TestCredentialsConfig run(WebDriver driver, List<InventoryLoader.PageInventory> inventory) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_SECONDS));
        String phoneSuffix = String.valueOf(System.currentTimeMillis()).substring(3, 13);
        String email = EMAIL_PREFIX + phoneSuffix + EMAIL_SUFFIX;
        String password = SIGNUP_PASSWORD;
        String companyName = "Test Company " + phoneSuffix;
        String companyWebsite = "https://example.com";
        String firstName = "Rohit";
        String lastName = "Test";
        String phoneNumber = generateUaePhoneNumber();

        waitForFormReady(wait, driver, inventory);
        sendKeys(wait, driver, inventory, "signup.company_name_inputbox", companyName);
        sendKeys(wait, driver, inventory, "signup.company_website_inputbox", companyWebsite);
        sendKeys(wait, driver, inventory, "signup.first_name_inputbox", firstName);
        sendKeys(wait, driver, inventory, "signup.last_name_inputbox", lastName);
        selectPhoneCountryUae(wait, driver, inventory);
        sendKeys(wait, driver, inventory, "signup.phone_number_inputbox", phoneNumber);
        sendKeys(wait, driver, inventory, "signup.email_inputbox", email);
        sendKeys(wait, driver, inventory, "signup.password_inputbox", password);

        selectFirstCompanyType(wait, driver, inventory);

        // Scroll to checkboxes section before clicking any (avoids element click intercepted)
        scrollToElement(wait, driver, inventory, "signup.accept_tnc");
        checkCheckbox(wait, driver, inventory, "signup.accept_tnc");
        checkCheckbox(wait, driver, inventory, "signup.accept_nda");
        checkCheckbox(wait, driver, inventory, "signup.whatsapp_optin");

        click(wait, driver, inventory, "signup.sendOtpButton");
        try {
            Thread.sleep(3000);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(ie);
        }
        // Check for server/validation errors (e.g. Bad Request) before waiting for navigation
        String pageText = driver.findElement(By.tagName("body")).getText();
        if (pageText != null) {
            if (pageText.contains("Bad Request")) {
                throw new RuntimeException("Sign up failed: 'Bad Request' displayed on page. Check form data (e.g. phone format, duplicate email) or server.");
            }
            if (pageText.contains("Invalid") && pageText.contains("request")) {
                throw new RuntimeException("Sign up failed: Invalid request error on page. Check form data or server.");
            }
        }
        wait.until(d -> d.getCurrentUrl().contains("otp") || d.getCurrentUrl().contains("verify") || d.getCurrentUrl().contains("home") || !d.getCurrentUrl().contains("signup"));
        LOG.info("SignupFlow: on OTP/verification page. Caller will verify OTP page UI and wait for manual OTP entry.");
        return new TestCredentialsConfig(email, password, phoneNumber, companyName, firstName, lastName);
    }

    private static String selector(List<InventoryLoader.PageInventory> inventory, String key) {
        String s = InventoryLoader.getSelectorByKey(inventory, key);
        return s != null && !s.isBlank() ? s : null;
    }

    private static void waitForFormReady(WebDriverWait wait, WebDriver driver, List<InventoryLoader.PageInventory> inventory) {
        String sel = selector(inventory, "signup.company_name_inputbox");
        if (sel != null) {
            By by = SelectorHelper.toBy(sel, Platform.WEB);
            wait.until(ExpectedConditions.elementToBeClickable(by));
        }
        try { Thread.sleep(300); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
    }

    private static void sendKeys(WebDriverWait wait, WebDriver driver, List<InventoryLoader.PageInventory> inventory,
                                 String key, String value) {
        String sel = selector(inventory, key);
        if (sel == null) return;
        By by = SelectorHelper.toBy(sel, Platform.WEB);
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(by));
        InteractionHelper.scrollIntoView(driver, el);
        el.click();
        if (driver instanceof JavascriptExecutor) {
            ((JavascriptExecutor) driver).executeScript(
                "var el = arguments[0], v = arguments[1];"
                + " el.focus();"
                + " try {"
                + "  var d = Object.getOwnPropertyDescriptor(Object.getPrototypeOf(el), 'value');"
                + "  if (d && d.set) { d.set.call(el, v); } else { el.value = v; }"
                + " } catch (e) { el.value = v; }"
                + " el.dispatchEvent(new Event('input', { bubbles: true }));"
                + " el.dispatchEvent(new Event('change', { bubbles: true }));",
                el, value);
        } else {
            el.clear();
            el.sendKeys(value);
        }
        try { Thread.sleep(150); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
    }

    /** Scroll to an element (e.g. first checkbox) so the section is in view before interacting. */
    private static void scrollToElement(WebDriverWait wait, WebDriver driver, List<InventoryLoader.PageInventory> inventory, String key) {
        String sel = selector(inventory, key);
        if (sel == null) return;
        By by = SelectorHelper.toBy(sel, Platform.WEB);
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(by));
        InteractionHelper.scrollIntoView(driver, el);
    }

    private static void checkCheckbox(WebDriverWait wait, WebDriver driver, List<InventoryLoader.PageInventory> inventory, String key) {
        String sel = selector(inventory, key);
        if (sel == null) return;
        By by = SelectorHelper.toBy(sel, Platform.WEB);
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(by));
        InteractionHelper.scrollIntoView(driver, el);
        if (driver instanceof JavascriptExecutor) {
            if (!el.isSelected()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
            }
        } else {
            el = wait.until(ExpectedConditions.elementToBeClickable(by));
            if (!el.isSelected()) el.click();
        }
    }

    private static void click(WebDriverWait wait, WebDriver driver, List<InventoryLoader.PageInventory> inventory, String key) {
        String sel = selector(inventory, key);
        if (sel == null) return;
        By by = SelectorHelper.toBy(sel, Platform.WEB);
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(by));
        InteractionHelper.scrollIntoViewAndClick(driver, el);
    }

    /** UAE phone: 9 digits starting with 54 or 55 (e.g. 541234567, 559876543). */
    private static String generateUaePhoneNumber() {
        String prefix = (System.currentTimeMillis() % 2 == 0) ? "54" : "55";
        String rest = String.valueOf(System.currentTimeMillis()).substring(4, 11);
        return prefix + rest;
    }

    private static void selectPhoneCountryUae(WebDriverWait wait, WebDriver driver, List<InventoryLoader.PageInventory> inventory) {
        String sel = selector(inventory, "signup.phone_country_dropdown");
        if (sel == null) return;
        By by = SelectorHelper.toBy(sel, Platform.WEB);
        WebElement trigger = wait.until(ExpectedConditions.elementToBeClickable(by));
        InteractionHelper.scrollIntoView(driver, trigger);
        InteractionHelper.scrollIntoViewAndClick(driver, trigger);
        try {
            By uaeBy = By.cssSelector("li[data-country-code='ae']");
            WebElement uaeOption = wait.until(ExpectedConditions.elementToBeClickable(uaeBy));
            InteractionHelper.scrollIntoViewAndClick(driver, uaeOption);
        } catch (Exception e) {
            By listItems = By.cssSelector(".country-list li");
            List<WebElement> options = driver.findElements(listItems);
            for (WebElement opt : options) {
                String text = opt.getText();
                if (text != null && (text.contains("United Arab Emirates") || text.contains("UAE") || text.contains("+971"))) {
                    InteractionHelper.scrollIntoViewAndClick(driver, opt);
                    return;
                }
            }
            throw new RuntimeException("UAE option not found in phone country dropdown", e);
        }
    }

    private static void selectFirstCompanyType(WebDriverWait wait, WebDriver driver, List<InventoryLoader.PageInventory> inventory) {
        String sel = selector(inventory, "signup.company_type");
        if (sel == null) return;
        By by = SelectorHelper.toBy(sel, Platform.WEB);
        WebElement control = wait.until(ExpectedConditions.elementToBeClickable(by));
        control.click();
        try {
            By menuOption = By.cssSelector("[id*='react-select'][id*='-option-']");
            WebElement firstOption = wait.until(ExpectedConditions.visibilityOfElementLocated(menuOption));
            firstOption.click();
        } catch (Exception e) {
            By fallback = By.cssSelector(".select__menu .select__option, [role='option']");
            WebElement firstOption = wait.until(ExpectedConditions.visibilityOfElementLocated(fallback));
            firstOption.click();
        }
    }
}
