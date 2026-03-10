package com.fincobox.uiautomation;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Creates a WebDriver for the configured platform (Web, Android, iOS).
 * Web supports multiple browsers via BROWSER env or config: chrome (default), firefox, safari.
 * Android/iOS use Appium and require a running Appium server (APPIUM_URL).
 */
public final class DriverFactory {

    private DriverFactory() {}

    public static WebDriver createDriver(AutomationConfig config, int pageLoadTimeoutSeconds) throws Exception {
        switch (config.getPlatform()) {
            case WEB:
                return createWebDriver(config, pageLoadTimeoutSeconds);
            case ANDROID:
                return createAndroidDriver(config, pageLoadTimeoutSeconds);
            case IOS:
                return createIosDriver(config, pageLoadTimeoutSeconds);
            default:
                return createWebDriver(config, pageLoadTimeoutSeconds);
        }
    }

    private static WebDriver createWebDriver(AutomationConfig config, int pageLoadTimeoutSeconds) {
        String browser = config.getBrowser();
        if (browser == null || browser.isBlank()) browser = "chrome";
        switch (browser) {
            case "firefox":
                return createFirefoxDriver(config, pageLoadTimeoutSeconds);
            case "safari":
                return createSafariDriver(config, pageLoadTimeoutSeconds);
            case "chrome":
            default:
                return createChromeDriver(config, pageLoadTimeoutSeconds);
        }
    }

    private static WebDriver createChromeDriver(AutomationConfig config, int pageLoadTimeoutSeconds) {
        ChromeOptions options = new ChromeOptions();
        // Docker/CI-friendly flags so Chromium starts reliably in containers (Jenkins, etc.)
        if (config.isHeadless()) {
            options.addArguments(
                "--headless=new",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--disable-software-rasterizer",
                "--disable-setuid-sandbox",
                "--remote-debugging-port=0",
                "--disable-extensions",
                "--disable-background-networking",
                "--disable-default-apps",
                "--no-first-run"
            );
        }
        // Use explicit browser binary on Linux (Chromium in Docker/Jenkins); allow override via env
        String binEnv = System.getenv("CHROME_BIN");
        if (binEnv == null || binEnv.isBlank()) {
            binEnv = System.getenv("CHROMIUM_BIN");
        }
        if (binEnv != null && !binEnv.isBlank() && Files.isExecutable(Path.of(binEnv))) {
            options.setBinary(binEnv);
        } else if (System.getProperty("os.name", "").toLowerCase().contains("linux")) {
            for (String path : new String[]{ "/usr/bin/chromium", "/usr/bin/chromium-browser", "/usr/bin/google-chrome" }) {
                if (Files.isExecutable(Path.of(path))) {
                    options.setBinary(path);
                    break;
                }
            }
        }
        WebDriver driver = new ChromeDriver(options);
        applyWebDriverDefaults(driver, pageLoadTimeoutSeconds);
        return driver;
    }

    private static WebDriver createFirefoxDriver(AutomationConfig config, int pageLoadTimeoutSeconds) {
        FirefoxOptions options = new FirefoxOptions();
        if (config.isHeadless()) {
            options.addArguments("--headless");
        }
        // Optional: use custom binary on Linux (e.g. CI)
        String binEnv = System.getenv("FIREFOX_BIN");
        if (binEnv != null && !binEnv.isBlank() && Files.isExecutable(Path.of(binEnv))) {
            options.setBinary(binEnv);
        }
        WebDriver driver = new FirefoxDriver(options);
        applyWebDriverDefaults(driver, pageLoadTimeoutSeconds);
        return driver;
    }

    private static WebDriver createSafariDriver(AutomationConfig config, int pageLoadTimeoutSeconds) {
        SafariOptions options = new SafariOptions();
        // Safari does not support headless on macOS in the same way; leave as-is.
        WebDriver driver = new SafariDriver(options);
        applyWebDriverDefaults(driver, pageLoadTimeoutSeconds);
        return driver;
    }

    private static void applyWebDriverDefaults(WebDriver driver, int pageLoadTimeoutSeconds) {
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeoutSeconds));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().window().maximize();
    }

    private static WebDriver createAndroidDriver(AutomationConfig config, int pageLoadTimeoutSeconds) throws Exception {
        UiAutomator2Options options = new UiAutomator2Options();
        if (config.getAndroidAppPath() != null && !config.getAndroidAppPath().isBlank()) {
            options.setApp(Path.of(config.getAndroidAppPath()).toAbsolutePath().toString());
        }
        if (config.getAndroidDeviceName() != null && !config.getAndroidDeviceName().isBlank()) {
            options.setDeviceName(config.getAndroidDeviceName());
        }
        if (config.getAndroidUdid() != null && !config.getAndroidUdid().isBlank()) {
            options.setUdid(config.getAndroidUdid());
        }
        URL appiumUrl = new URL(config.getAppiumUrl());
        AndroidDriver driver = new AndroidDriver(appiumUrl, options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeoutSeconds));
        return driver;
    }

    private static WebDriver createIosDriver(AutomationConfig config, int pageLoadTimeoutSeconds) throws Exception {
        XCUITestOptions options = new XCUITestOptions();
        if (config.getIosAppPath() != null && !config.getIosAppPath().isBlank()) {
            options.setApp(Path.of(config.getIosAppPath()).toAbsolutePath().toString());
        }
        if (config.getIosDeviceName() != null && !config.getIosDeviceName().isBlank()) {
            options.setDeviceName(config.getIosDeviceName());
        }
        if (config.getIosUdid() != null && !config.getIosUdid().isBlank()) {
            options.setUdid(config.getIosUdid());
        }
        URL appiumUrl = new URL(config.getAppiumUrl());
        IOSDriver driver = new IOSDriver(appiumUrl, options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeoutSeconds));
        return driver;
    }
}
