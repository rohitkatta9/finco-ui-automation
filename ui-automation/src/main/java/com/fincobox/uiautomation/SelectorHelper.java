package com.fincobox.uiautomation;

import org.openqa.selenium.By;

import io.appium.java_client.AppiumBy;

/**
 * Converts selector strings from the inventory to Selenium/Appium By.
 * Platform-agnostic: same prefix rules; on mobile, accessibilityId and id map to Appium locators.
 * Supports: css (web), xpath:, id:, accessibilityId:, text= (XPath), name: (iOS accessibility label).
 */
public final class SelectorHelper {

    private SelectorHelper() {}

    /** Default to WEB for backward compatibility. */
    public static By toBy(String selector) {
        return toBy(selector, Platform.WEB);
    }

    public static By toBy(String selector, Platform platform) {
        if (selector == null || selector.isBlank()) {
            return platform.isWeb() ? By.cssSelector("body") : By.xpath("//*");
        }
        String s = selector.strip();
        if (s.startsWith("accessibilityId:") || s.startsWith("accessibility-id:")) {
            String value = s.contains(":") ? s.substring(s.indexOf(':') + 1).trim() : "";
            return platform.isMobile() ? AppiumBy.accessibilityId(value) : By.xpath("//*[@aria-label='" + value + "' or @content-desc='" + value + "']");
        }
        if (s.startsWith("id:")) {
            String value = s.substring(3).trim();
            if (platform.isAndroid()) return AppiumBy.id(value);
            if (platform.isIos()) return By.id(value);
            return By.id(value);
        }
        if (s.startsWith("name:")) {
            String value = s.substring(5).trim();
            if (platform.isIos()) return AppiumBy.name(value);
            if (platform.isAndroid()) return AppiumBy.accessibilityId(value);
            return By.xpath("//*[@name='" + value + "' or @aria-label='" + value + "']");
        }
        if (s.startsWith("text=")) {
            // XPath: use double-quoted strings so apostrophes (e.g. "Don't") need no escape; escape " in text as ""
            String text = s.substring(5).trim().replace("\"", "\"\"");
            return By.xpath("//*[contains(text(),\"" + text + "\") or contains(@content-desc,\"" + text + "\") or contains(@label,\"" + text + "\")]");
        }
        if (s.startsWith("xpath:")) {
            return By.xpath(s.substring(6).trim());
        }
        if (platform.isWeb()) {
            return By.cssSelector(s);
        }
        return By.xpath(s.startsWith("//") ? s : "//*[@content-desc='" + s + "' or @text='" + s + "' or @label='" + s + "']");
    }
}
