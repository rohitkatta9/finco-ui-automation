package com.fincobox.uiautomation;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

/**
 * Captures screenshot from WebDriver and saves to the given directory.
 * Returns the relative path (e.g. "screenshots/name.png") for use in reports.
 */
public final class ScreenshotHelper {

    private ScreenshotHelper() {}

    /**
     * @param driver        WebDriver
     * @param screenshotsDir directory under REPORT_DIR (e.g. reportDir.resolve("screenshots"))
     * @param baseName       base filename without extension (e.g. "login_login.email")
     * @return relative path from parent of screenshotsDir, e.g. "screenshots/login_login.email_2024-01-15T12-30-45.png"
     */
    public static String capture(WebDriver driver, Path screenshotsDir, String baseName) {
        if (driver == null) return null;
        try {
            Files.createDirectories(screenshotsDir);
            String safeName = (baseName != null ? baseName : "screenshot")
                .replaceAll("[^a-zA-Z0-9._-]", "_");
            String fileName = safeName + "_" + Instant.now().toString().replace(":", "-").substring(0, 19) + ".png";
            Path file = screenshotsDir.resolve(fileName);
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(file, bytes);
            Path parent = screenshotsDir.getParent();
            Path relative = parent != null ? parent.relativize(file) : file.getFileName();
            return relative.toString().replace('\\', '/');
        } catch (IOException e) {
            return null;
        }
    }
}
