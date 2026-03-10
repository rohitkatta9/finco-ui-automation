package com.fincobox.uiautomation.report;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.fincobox.uiautomation.tests.BaseTest;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.IClass;
import org.testng.IExecutionListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Base64;

/**
 * TestNG listener for industry-grade ExtentReports integration. Handles:
 * - Test execution summary (pass/fail/skip)
 * - Per-test execution time
 * - Screenshot on failure (automatic, no logic in tests)
 * - Exception stack traces
 * - Retry attempt information
 * Thread-safe for parallel execution; all reporting logic lives here, not in test classes.
 */
public class ExtentTestNGListener implements ITestListener, IExecutionListener {

    private static final ThreadLocal<Long> testStartTimeMillis = new ThreadLocal<>();

    @Override
    public void onExecutionStart() {
        ExtentReportManager.getExtent();
    }

    @Override
    public void onExecutionFinish() {
        ExtentReportManager.flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        testStartTimeMillis.set(System.currentTimeMillis());
        String className = getTestClassName(result);
        String methodName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        if (description == null || description.isEmpty()) {
            description = methodName;
        }
        int invocation = getInvocationCount(result);
        if (invocation > 1) {
            description = description + " [Retry attempt " + invocation + "]";
        }
        ExtentTest test = ExtentReportManager.getExtent()
                .createTest(className + " :: " + methodName, description);
        test.assignCategory(className);
        ExtentReportManager.setCurrentTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = ExtentReportManager.getCurrentTest();
        if (test != null) {
            logDuration(test, result);
            test.pass("Test passed.");
        }
        ExtentReportManager.clearCurrentTest();
        testStartTimeMillis.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = ExtentReportManager.getCurrentTest();
        if (test != null) {
            logDuration(test, result);
            Throwable throwable = result.getThrowable();
            try {
                String screenshotBase64 = takeScreenshotBase64(result);
                if (screenshotBase64 != null) {
                    test.fail(throwable != null ? throwable : new AssertionError("Test failed."))
                            .addScreenCaptureFromBase64String(screenshotBase64, "Failure screenshot");
                } else {
                    if (throwable != null) {
                        test.fail(throwable); // ExtentReports attaches full stack trace
                    } else {
                        test.fail("Test failed.");
                    }
                }
            } catch (Exception e) {
                if (throwable != null) test.fail(throwable);
                else test.fail("Test failed.");
            }
        }
        ExtentReportManager.clearCurrentTest();
        testStartTimeMillis.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = ExtentReportManager.getCurrentTest();
        if (test != null) {
            logDuration(test, result);
            Throwable throwable = result.getThrowable();
            if (throwable != null) {
                test.skip(throwable);
            } else {
                test.log(Status.SKIP, "Test skipped.");
            }
        }
        ExtentReportManager.clearCurrentTest();
        testStartTimeMillis.remove();
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        ExtentTest test = ExtentReportManager.getCurrentTest();
        if (test != null) {
            logDuration(test, result);
            test.warning("Failed but within success percentage.");
        }
        ExtentReportManager.clearCurrentTest();
        testStartTimeMillis.remove();
    }

    private static void logDuration(ExtentTest test, ITestResult result) {
        Long start = testStartTimeMillis.get();
        if (start != null) {
            long durationMs = System.currentTimeMillis() - start;
            test.info("Execution time: " + ExtentReportManager.formatDuration(durationMs));
        }
    }

    private static int getInvocationCount(ITestResult result) {
        try {
            return result.getMethod().getCurrentInvocationCount();
        } catch (Exception e) {
            return 1;
        }
    }

    private static String getTestClassName(ITestResult result) {
        IClass testClass = result.getTestClass();
        if (testClass != null) {
            Class<?> clazz = testClass.getRealClass();
            if (clazz != null) {
                return clazz.getSimpleName();
            }
        }
        return "Unknown";
    }

    private static String takeScreenshotBase64(ITestResult result) {
        try {
            Object instance = result.getInstance();
            if (!(instance instanceof BaseTest)) return null;
            WebDriver driver = ((BaseTest) instance).getDriver();
            if (driver == null || !(driver instanceof TakesScreenshot)) return null;
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            return null;
        }
    }
}
