package com.fincobox.uiautomation.pages;

import com.fincobox.uiautomation.InteractionHelper;
import com.fincobox.uiautomation.InventoryLoader;
import com.fincobox.uiautomation.Platform;
import com.fincobox.uiautomation.SelectorHelper;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Page Object for the Landing (Home/Dashboard) page after login/OTP.
 */
public class LandingPage extends BasePage {

    public static final String KEY_GREETING = "landing.greeting";
    public static final String KEY_MY_PROFILE = "landing.myProfile";
    public static final String KEY_MY_PROFILE_LINK = "landing.myProfileLink";
    public static final String KEY_UPLOAD_DOCUMENTS_TITLE = "landing.uploadDocumentsTitle";
    public static final String KEY_UPLOAD_BUTTON = "landing.uploadButton";
    public static final String KEY_NEXT_BUTTON = "landing.nextButton";
    public static final String KEY_NEXT_BUTTON_DISABLED_TOOLTIP = "landing.nextButtonDisabledTooltip";

    public LandingPage(WebDriver driver, WebDriverWait wait, String baseUrl, Platform platform,
                      List<InventoryLoader.PageInventory> inventory) {
        super(driver, wait, baseUrl, platform, inventory);
    }

    /** Click the UPLOAD button to open Upload Documents modal (scrolls into view if needed). */
    public void clickUploadButton() {
        scrollIntoViewAndClickByKey(KEY_UPLOAD_BUTTON);
    }

    /** Wait until landing page is loaded (upload button visible). */
    public void waitUntilLoaded() {
        waitUntilLoaded(KEY_UPLOAD_BUTTON, KEY_GREETING);
    }

    /** Click My Profile link (opens dropdown). */
    public void clickMyProfile() {
        clickByKey(KEY_MY_PROFILE_LINK);
    }

    /** Open My Profile dropdown menu. */
    public void openMyProfileMenu() {
        clickByKey(KEY_MY_PROFILE_LINK);
    }

    /** Close profile menu (escape). */
    public void closeProfileMenu() {
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
    }

    /** Whether the Next button is disabled (e.g. before completing steps). */
    public boolean isNextButtonDisabled() {
        String sel = InventoryLoader.getSelectorByKey(inventory, KEY_NEXT_BUTTON);
        if (sel == null || sel.isBlank()) return false;
        By nextBy = SelectorHelper.toBy(sel, platform);
        WebElement nextBtn = wait.until(ExpectedConditions.presenceOfElementLocated(nextBy));
        InteractionHelper.scrollIntoView(driver, nextBtn);
        String btnClass = nextBtn.getAttribute("class");
        return !nextBtn.isEnabled()
            || "true".equals(nextBtn.getAttribute("aria-disabled"))
            || nextBtn.getAttribute("disabled") != null
            || (btnClass != null && (btnClass.contains("p-disabled") || btnClass.contains("disabled-btn")));
    }

    /** Hover Next button (e.g. to trigger tooltip). */
    public void hoverNextButton() {
        String sel = InventoryLoader.getSelectorByKey(inventory, KEY_NEXT_BUTTON);
        if (sel == null || sel.isBlank()) return;
        By nextBy = SelectorHelper.toBy(sel, platform);
        WebElement nextBtn = wait.until(ExpectedConditions.presenceOfElementLocated(nextBy));
        InteractionHelper.scrollIntoView(driver, nextBtn);
        if (driver instanceof org.openqa.selenium.JavascriptExecutor) {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "var el = arguments[0]; el.dispatchEvent(new MouseEvent('mouseenter', { bubbles: true, view: window }));",
                nextBtn);
        }
        new Actions(driver).moveToElement(nextBtn, 1, 1).perform();
    }

    private static final By PROFILE_MENU_CHANGE_PASSWORD = By.xpath("//div[contains(@class,'dropdown-menu')]//div[contains(@class,'action_button') and contains(.,'Change password')]");
    private static final By PROFILE_MENU_LOGOUT = By.xpath("//div[contains(@class,'dropdown-menu')]//span[contains(.,'Log out')] | //div[contains(@class,'dropdown-menu')]//div[contains(.,'Log out')]");

    /** Whether Change password option is visible in the open profile menu. */
    public boolean isChangePasswordOptionVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PROFILE_MENU_CHANGE_PASSWORD)).isDisplayed();
    }

    /** Whether Log out option is visible in the open profile menu. */
    public boolean isLogoutOptionVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PROFILE_MENU_LOGOUT)).isDisplayed();
    }
}
