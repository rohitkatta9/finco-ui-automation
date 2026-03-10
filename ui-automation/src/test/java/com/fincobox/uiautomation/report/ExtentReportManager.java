package com.fincobox.uiautomation.report;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.nio.file.Path;
import java.util.Locale;

/**
 * Central, thread-safe manager for ExtentReports. Single instance per run with
 * ExtentSparkReporter (HTML). Provides environment details, execution timing, and
 * thread-local current test for step logging. Used only by listeners; no reporting
 * logic in test classes.
 */
public final class ExtentReportManager {

    private static final String REPORT_DIR_ENV = "REPORT_DIR";
    private static final String DEFAULT_REPORT_DIR = "target/extent-reports";
    private static final String REPORT_FILE_NAME = "extent-report.html";

    private static volatile ExtentReports extent;
    private static volatile long suiteStartTimeMillis;
    private static final ThreadLocal<ExtentTest> currentTest = new ThreadLocal<>();

    private ExtentReportManager() {}

    /**
     * Initialize report and record suite start time. Safe to call multiple times; subsequent calls no-op.
     * Call from IExecutionListener.onExecutionStart().
     */
    public static synchronized ExtentReports getExtent() {
        if (extent == null) {
            suiteStartTimeMillis = System.currentTimeMillis();
            String reportDir = System.getenv(REPORT_DIR_ENV);
            if (reportDir == null || reportDir.isBlank()) {
                reportDir = DEFAULT_REPORT_DIR;
            }
            Path reportPath = Path.of(reportDir).resolve(REPORT_FILE_NAME);
            reportPath.getParent().toFile().mkdirs();

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath.toFile());
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Fincobox UI Automation – Test Execution Report");
            spark.config().setReportName("Fincobox UI Automation – Execution Report");
            spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");
            // CI-friendly: use bundled assets so report works without CDN (e.g. artifact upload)
            try {
                spark.config().enableOfflineMode(true);
            } catch (Exception ignored) { /* not available in all versions */ }

            extent = new ExtentReports();
            extent.attachReporter(spark);
            setEnvironmentInfo();
        }
        return extent;
    }

    /** Set OS, Java, browser, environment. Safe to call from listener without ConfigManager. */
    private static void setEnvironmentInfo() {
        if (extent == null) return;
        extent.setSystemInfo("Project", "Fincobox UI Automation");
        extent.setSystemInfo("Java", System.getProperty("java.version", "unknown"));
        extent.setSystemInfo("OS", System.getProperty("os.name", "unknown") + " " + System.getProperty("os.arch", ""));
        String platform = System.getenv("PLATFORM");
        if (platform == null || platform.isBlank()) platform = "web";
        String browser = System.getenv("BROWSER");
        if (browser == null || browser.isBlank()) browser = "chrome";
        switch (platform.toLowerCase(Locale.ROOT)) {
            case "android" -> extent.setSystemInfo("Browser/Device", "Android");
            case "ios" -> extent.setSystemInfo("Browser/Device", "iOS");
            default -> extent.setSystemInfo("Browser", browser.substring(0, 1).toUpperCase(Locale.ROOT) + browser.substring(1).toLowerCase(Locale.ROOT));
        }
        String baseUrl = System.getenv("BASE_URL");
        extent.setSystemInfo("Environment", (baseUrl != null && !baseUrl.isBlank()) ? baseUrl : "UAT (default)");
        String ci = System.getenv("CI");
        extent.setSystemInfo("CI/CD", "true".equalsIgnoreCase(ci) ? "Yes" : "No");
    }

    /**
     * Set total execution time and flush. Call from IExecutionListener.onExecutionFinish().
     * Thread-safe.
     */
    public static synchronized void flush() {
        if (extent != null) {
            long totalMs = System.currentTimeMillis() - suiteStartTimeMillis;
            extent.setSystemInfo("Total execution time", formatDuration(totalMs));
            extent.flush();
        }
    }

    public static String formatDuration(long millis) {
        if (millis < 1000) return millis + " ms";
        long sec = millis / 1000;
        long min = sec / 60;
        sec = sec % 60;
        if (min > 0) return String.format("%d m %d s", min, sec);
        return String.format("%d s", sec);
    }

    /** Set the current test node for this thread (used by listener only). */
    public static void setCurrentTest(ExtentTest test) {
        currentTest.set(test);
    }

    /** Get the current test node; ReportUtils uses this for step logging. */
    public static ExtentTest getCurrentTest() {
        return currentTest.get();
    }

    /** Clear current test after each test finish. */
    public static void clearCurrentTest() {
        currentTest.remove();
    }

    /** Reset for a new run (e.g. next suite). */
    public static synchronized void reset() {
        clearCurrentTest();
        extent = null;
    }
}
