package com.fincobox.uiautomation.driver;

import com.fincobox.uiautomation.AutomationConfig;
import com.fincobox.uiautomation.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Manages WebDriver lifecycle per thread. Parallel-execution safe via ThreadLocal.
 * Tests obtain the driver via getDriver(); framework (or listener) calls init() and quit().
 */
public final class DriverManager {

    private static final int DEFAULT_WAIT_SECONDS = 15;

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<WebDriverWait> WAIT = new ThreadLocal<>();
    private static final ThreadLocal<Integer> WAIT_SECONDS = new ThreadLocal<>();

    private DriverManager() {}

    /**
     * Initialize driver for the current thread. Idempotent per thread; second call without quit() reuses existing driver.
     */
    public static WebDriver init(AutomationConfig config, int pageLoadTimeoutSeconds) {
        if (DRIVER.get() != null) return DRIVER.get();
        try {
            WebDriver driver = DriverFactory.createDriver(config, pageLoadTimeoutSeconds);
            int waitSec = pageLoadTimeoutSeconds > 0 ? pageLoadTimeoutSeconds : DEFAULT_WAIT_SECONDS;
            WAIT_SECONDS.set(waitSec);
            DRIVER.set(driver);
            WAIT.set(new WebDriverWait(driver, Duration.ofSeconds(waitSec)));
            return driver;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to create WebDriver", e);
        }
    }

    /** Get driver for current thread; null if not initialized. */
    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    /** Get WebDriverWait for current thread; null if driver not initialized. */
    public static WebDriverWait getWait() {
        return WAIT.get();
    }

    /** Get wait timeout in seconds for current thread. */
    public static int getWaitSeconds() {
        Integer sec = WAIT_SECONDS.get();
        return sec != null ? sec : DEFAULT_WAIT_SECONDS;
    }

    /** Quit driver for current thread and clear ThreadLocal. No-op if never initialized. */
    public static void quit() {
        WebDriver d = DRIVER.get();
        if (d != null) {
            try { d.quit(); } catch (Exception ignored) { }
            DRIVER.remove();
            WAIT.remove();
            WAIT_SECONDS.remove();
        }
    }

    /** True if current thread has an active driver. */
    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }
}
