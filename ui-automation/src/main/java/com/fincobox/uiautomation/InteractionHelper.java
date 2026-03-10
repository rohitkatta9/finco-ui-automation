package com.fincobox.uiautomation;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Generic interaction helpers: scroll element into view and click without interception.
 * Use when elements are below the fold or overlapped by sticky/fixed UI.
 */
public final class InteractionHelper {

    private InteractionHelper() {}

    /**
     * Scroll the element into view (centered in the viewport) so it can be clicked.
     * Safe to call even if the element is already visible.
     */
    public static void scrollIntoView(WebDriver driver, WebElement element) {
        if (driver == null || element == null) return;
        if (driver instanceof JavascriptExecutor) {
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'instant',block:'center',inline:'nearest'});",
                element);
        }
    }

    /**
     * Scroll the element into view then click it via JavaScript to avoid "element click intercepted"
     * when the element is overlapped or below the fold.
     */
    public static void scrollIntoViewAndClick(WebDriver driver, WebElement element) {
        scrollIntoView(driver, element);
        if (driver instanceof JavascriptExecutor) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        } else {
            element.click();
        }
    }
}
