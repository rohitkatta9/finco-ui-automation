package com.fincobox.uiautomation.utils;

import org.openqa.selenium.WebDriver;

import java.util.Set;

/**
 * Browser window and tab utilities. Runner-agnostic.
 */
public final class WindowUtils {

    private WindowUtils() {}

    public static String getCurrentWindowHandle(WebDriver driver) {
        return driver.getWindowHandle();
    }

    public static Set<String> getAllWindowHandles(WebDriver driver) {
        return driver.getWindowHandles();
    }

    public static void switchToWindow(WebDriver driver, String handle) {
        driver.switchTo().window(handle);
    }

    public static void switchToNewWindow(WebDriver driver) {
        Set<String> before = driver.getWindowHandles();
        for (String h : driver.getWindowHandles()) {
            if (!before.contains(h)) {
                driver.switchTo().window(h);
                return;
            }
        }
        Set<String> after = driver.getWindowHandles();
        after.removeAll(before);
        if (!after.isEmpty()) driver.switchTo().window(after.iterator().next());
    }

    public static void closeCurrentWindow(WebDriver driver) {
        driver.close();
    }

    public static void maximize(WebDriver driver) {
        driver.manage().window().maximize();
    }

    public static void fullscreen(WebDriver driver) {
        driver.manage().window().fullscreen();
    }
}
