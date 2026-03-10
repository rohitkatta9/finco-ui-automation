package com.fincobox.uiautomation.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Alert (JS alert/confirm/prompt) utilities. Runner-agnostic.
 */
public final class AlertUtils {

    private AlertUtils() {}

    /** Wait for an alert to be present (default 5s). */
    public static org.openqa.selenium.Alert waitForAlert(WebDriver driver, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds > 0 ? timeoutSeconds : 5))
            .until(ExpectedConditions.alertIsPresent());
    }

    public static void acceptAlert(WebDriver driver) {
        driver.switchTo().alert().accept();
    }

    public static void dismissAlert(WebDriver driver) {
        driver.switchTo().alert().dismiss();
    }

    public static String getAlertText(WebDriver driver) {
        return driver.switchTo().alert().getText();
    }

    public static void sendKeysToAlert(WebDriver driver, String keys) {
        driver.switchTo().alert().sendKeys(keys);
    }
}
