package com.fincobox.uiautomation.pages;

import com.fincobox.uiautomation.InteractionHelper;
import com.fincobox.uiautomation.InventoryLoader;
import com.fincobox.uiautomation.Platform;
import com.fincobox.uiautomation.SelectorHelper;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Base class for all Page Objects (POM). Holds driver, wait, baseUrl, platform and inventory
 * for resolving selectors by element key.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final String baseUrl;
    protected final Platform platform;
    protected final List<InventoryLoader.PageInventory> inventory;

    protected BasePage(WebDriver driver, WebDriverWait wait, String baseUrl, Platform platform,
                      List<InventoryLoader.PageInventory> inventory) {
        this.driver = driver;
        this.wait = wait;
        this.baseUrl = baseUrl != null ? baseUrl.replaceAll("/$", "") : "";
        this.platform = platform != null ? platform : Platform.WEB;
        this.inventory = inventory;
    }

    /** Resolve By locator for an element key from the inventory. */
    protected By byKey(String elementKey) {
        String selector = InventoryLoader.getSelectorByKey(inventory, elementKey);
        if (selector == null || selector.isBlank()) {
            return platform.isWeb() ? By.cssSelector("body") : By.xpath("//*");
        }
        return SelectorHelper.toBy(selector, platform);
    }

    /** Navigate to a path (e.g. /login). */
    public void navigateTo(String path) {
        String url = baseUrl + (path.startsWith("/") ? path : "/" + path);
        driver.get(url);
    }

    /** Wait for element to be visible and return it. */
    public WebElement waitForVisible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    /** Wait for element to be present. */
    public WebElement waitForPresent(By by) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(by));
    }

    /** Wait for element to be clickable and return it. */
    public WebElement waitForClickable(By by) {
        return wait.until(ExpectedConditions.elementToBeClickable(by));
    }

    /** Check if element is displayed (after short wait). */
    public boolean isDisplayed(By by) {
        try {
            WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(by));
            return el != null && el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Check if element identified by inventory key is displayed. */
    public boolean isDisplayedByKey(String elementKey) {
        return isDisplayed(byKey(elementKey));
    }

    /** Wait until the element for the given key is visible. Use instead of hard waits after navigation. */
    public void waitUntilVisibleByKey(String elementKey) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(byKey(elementKey)));
    }

    /** Wait until at least one of the given element keys is visible (e.g. for "page loaded" state). */
    public void waitUntilLoaded(String... firstVisibleKeys) {
        if (firstVisibleKeys == null || firstVisibleKeys.length == 0) return;
        for (String key : firstVisibleKeys) {
            try {
                waitUntilVisibleByKey(key);
                return;
            } catch (Exception ignored) { /* try next */ }
        }
        waitUntilVisibleByKey(firstVisibleKeys[0]); // fail with first key
    }

    /** Click element by By. */
    public void click(By by) {
        waitForClickable(by).click();
    }

    /** Click element by inventory key. */
    public void clickByKey(String elementKey) {
        click(byKey(elementKey));
    }

    /** Type into element identified by key (appends; does not clear). */
    protected void typeByKey(String elementKey, String text) {
        if (text == null) return;
        WebElement el = waitForVisible(byKey(elementKey));
        el.clear();
        el.sendKeys(text);
    }

    /** Scroll element into view and click (for elements below fold or overlapped). */
    protected void scrollIntoViewAndClick(By by) {
        WebElement el = waitForClickable(by);
        InteractionHelper.scrollIntoViewAndClick(driver, el);
    }

    /** Scroll into view and click by inventory key. */
    protected void scrollIntoViewAndClickByKey(String elementKey) {
        scrollIntoViewAndClick(byKey(elementKey));
    }

    public String getBaseUrl() { return baseUrl; }
    public Platform getPlatform() { return platform; }
}
