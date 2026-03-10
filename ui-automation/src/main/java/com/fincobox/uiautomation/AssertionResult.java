package com.fincobox.uiautomation;

import java.util.ArrayList;
import java.util.List;

/**
 * Result of one assertion (one element on one page).
 * screenshotPath is set on failure (relative path for report, e.g. screenshots/...).
 * category groups tests by functionality in the report (e.g. "Sign In", "Sign Up", "OTP Verification").
 */
public final class AssertionResult {
    public final String pageId;
    public final String route;
    public final String elementKey;
    public final boolean passed;
    public final String message;
    public final String screenshotPath;
    /** Display category for report grouping (e.g. "Sign In", "Sign Up Flow"). Null = use pageId. */
    public final String category;

    public AssertionResult(String pageId, String route, String elementKey, boolean passed, String message) {
        this(pageId, route, elementKey, passed, message, null, null);
    }

    public AssertionResult(String pageId, String route, String elementKey, boolean passed, String message, String screenshotPath) {
        this(pageId, route, elementKey, passed, message, screenshotPath, null);
    }

    public AssertionResult(String pageId, String route, String elementKey, boolean passed, String message, String screenshotPath, String category) {
        this.pageId = pageId;
        this.route = route;
        this.elementKey = elementKey;
        this.passed = passed;
        this.message = message != null ? message : "";
        this.screenshotPath = screenshotPath;
        this.category = category;
    }

    public static final class RunReport {
        public String baseUrl;
        public String branch;
        public String timestamp;
        public int total;
        public int passed;
        public int failed;
        /** Total execution time in milliseconds (all test cases). */
        public long durationMs;
        public List<AssertionResult> results = new ArrayList<>();
        public List<AssertionResult> mandatoryFieldFailures = new ArrayList<>();
    }
}
