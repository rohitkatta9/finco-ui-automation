package com.fincobox.uiautomation.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Centralized wait utilities. Use for explicit waits; avoid mixing with implicit waits.
 * Runner-agnostic; receives WebDriver.
 */
public final class WaitUtils {

    private WaitUtils() {}

    public static WebElement waitForVisible(WebDriver driver, By by, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
            .until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public static WebElement waitForPresent(WebDriver driver, By by, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
            .until(ExpectedConditions.presenceOfElementLocated(by));
    }

    public static WebElement waitForClickable(WebDriver driver, By by, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
            .until(ExpectedConditions.elementToBeClickable(by));
    }

    public static boolean waitForCondition(WebDriver driver, ExpectedCondition<Boolean> condition, int timeoutSeconds) {
        return Boolean.TRUE.equals(new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(condition));
    }

    public static List<WebElement> waitForAllVisible(WebDriver driver, By by, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
            .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(by));
    }

    public static void waitForUrlContains(WebDriver driver, String substring, int timeoutSeconds) {
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
            .until(ExpectedConditions.urlContains(substring));
    }

    public static void waitForUrlNotEquals(WebDriver driver, String url, int timeoutSeconds) {
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
            .until(d -> !url.equals(d.getCurrentUrl()));
    }

    /** Wait for element to be stale (e.g. after navigation). */
    public static void waitForStaleness(WebDriver driver, WebElement element, int timeoutSeconds) {
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
            .until(ExpectedConditions.stalenessOf(element));
    }
}
