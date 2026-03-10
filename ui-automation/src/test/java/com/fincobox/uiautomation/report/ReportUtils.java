package com.fincobox.uiautomation.report;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

/**
 * Utility for step-level logging in reports. Tests call these methods only when they want
 * to add a step; no Extent API or reporting logic inside test classes. Thread-safe when
 * used with ExtentReportManager's thread-local current test.
 */
public final class ReportUtils {

    private ReportUtils() {}

    /**
     * Log a step to the current test in the report (info level). No-op if no report or no current test.
     * Use for meaningful steps, e.g. "Navigated to login page", "Entered credentials".
     */
    public static void logStep(String message) {
        logStep(message, Status.INFO);
    }

    /**
     * Log a step with a specific status. No-op if no current test.
     */
    public static void logStep(String message, Status status) {
        ExtentTest test = ExtentReportManager.getCurrentTest();
        if (test != null && message != null && !message.isBlank()) {
            test.log(status, message);
        }
    }

    /** Log a pass step (e.g. "Element verified"). */
    public static void logPass(String message) {
        logStep(message, Status.PASS);
    }

    /** Log a warning step. */
    public static void logWarning(String message) {
        logStep(message, Status.WARNING);
    }
}
