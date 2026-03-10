package com.fincobox.uiautomation.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Frame/iframe switch utilities. Runner-agnostic.
 */
public final class FrameUtils {

    private FrameUtils() {}

    public static void switchToDefaultContent(WebDriver driver) {
        driver.switchTo().defaultContent();
    }

    public static void switchToFrame(WebDriver driver, int index) {
        driver.switchTo().frame(index);
    }

    public static void switchToFrame(WebDriver driver, String nameOrId) {
        driver.switchTo().frame(nameOrId);
    }

    public static void switchToFrame(WebDriver driver, WebElement frameElement) {
        driver.switchTo().frame(frameElement);
    }

    public static void switchToParentFrame(WebDriver driver) {
        driver.switchTo().parentFrame();
    }
}
