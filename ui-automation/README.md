# UI Automation (platform-agnostic: Web, Android, iOS)

Runs UI assertions from `docs/automation/ui-inventory.yaml` (and optional platform-specific `ui-inventory-android.yaml`, `ui-inventory-ios.yaml`). Uses **Extent Reports**, **screenshots on failure**, and **logging at critical points**. Same flow for **Web** (Selenium), **Android** (Appium), and **iOS** (Appium).

**Framework architecture:** ConfigManager, DriverManager (ThreadLocal), POM, and utility layer (waits, windows, frames, alerts) are described in [FRAMEWORK.md](FRAMEWORK.md). Design is parallel-safe, CI/CD-ready, and runner-agnostic (TestNG as execution layer only).

**Versioning:** The framework uses semantic versioning (see [VERSIONING.md](VERSIONING.md)). Release history is in [CHANGELOG.md](CHANGELOG.md). Current version: `1.0.0` (in `pom.xml`).

## Requirements

- Java 17+
- Maven 3.8+
- **Web:** Chrome (default), Firefox, or Safari
- **Android / iOS:** Appium server, device or emulator, and app (or bundle)

## Platform selection

Set **`PLATFORM`** to `web`, `android`, or `ios` (default: `web`).

- **Web:** Set `BASE_URL` (default: **UAT** `https://www.uat-app.fincobox.com`). Set **`BROWSER`** to `chrome` (default), `firefox`, or `safari` to choose the browser. Uses Selenium WebDriver (ChromeDriver, GeckoDriver, or SafariDriver).
- **Android:** Set `APPIUM_URL` (default `http://127.0.0.1:4723`), optionally `ANDROID_APP`, `ANDROID_DEVICE_NAME`, `ANDROID_UDID`. Uses Appium UiAutomator2.
- **iOS:** Set `APPIUM_URL`, optionally `IOS_APP`, `IOS_DEVICE_NAME`, `IOS_UDID`. Uses Appium XCUITest.

Optional: add `docs/automation/automation-config.yaml` (see `automation-config.yaml.example`) to set platform and capabilities; env vars override the file.

## Selectors (platform-agnostic)

Use the same prefix rules in inventory YAML; the runner maps them per platform:

| Prefix | Web | Android | iOS |
|--------|-----|---------|-----|
| (none) | CSS | XPath fallback | XPath fallback |
| `id:` | By.id | AppiumBy.id (resource-id) | By.id |
| `accessibilityId:` | XPath aria-label | AppiumBy.accessibilityId | AppiumBy.accessibilityId |
| `name:` | XPath | accessibilityId | AppiumBy.name |
| `text=` | XPath contains text | XPath | XPath |
| `xpath:` | By.xpath | By.xpath | By.xpath |

For mobile, prefer `ui-inventory-android.yaml` / `ui-inventory-ios.yaml` and `mandatory-fields-android.yaml` / `mandatory-fields-ios.yaml` with `accessibilityId:` or `id:` selectors.

## Run locally

### TestNG tests (Page Object Model)

From `ui-automation`:

```bash
mvn test
```

**Default run: all test classes in parallel**  
By default, `mvn test` runs the suite `suites/all-tests.xml`: all test classes run with **parallel execution** (one thread per class, `thread-count=4`). The **Extent report** lists every test method (e.g. `LoginPageTest :: loginPage_elements_visible`, `MerchantJourneyTest :: fullMerchantJourney`) so you see a detailed list of what ran. For the full merchant journey in a single browser session, run `MerchantJourneyTest` (included in the default suite). That test covers:  
1. **Login page** → verify all UI elements  
2. **Navigate to Sign up** → verify all Sign up UI elements  
3. **Sign up flow** → fill form, Send OTP  
4. **OTP page** → verify UI, wait 15s for manual OTP, click Verify OTP  
5. **Landing page** → verify UI, Next button tooltip, My Profile menu  
6. **Upload Documents modal** → verify UI, dropdown options, Add Bank form, Add Marketplace form  

- **Default target:** **UAT** ([https://www.uat-app.fincobox.com](https://www.uat-app.fincobox.com/)).
- If the reachability check fails, use: `SKIP_REACHABILITY_CHECK=true mvn test`
- **Run a specific suite:** `mvn test -DsuiteXmlFile=suites/upload-documents-only.xml` (see suite table below).
- **Run per-page test classes only:** `mvn test -Dtest=*PageTest`
- **Browser:** `BROWSER=firefox mvn test` or `BROWSER=safari mvn test` (default: `chrome`). Safari requires macOS.
- Override with `BASE_URL` or `baseUrl` in `docs/automation/automation-config.yaml` for another environment.

**All test classes** (in package `com.fincobox.uiautomation.tests`, under `src/test/java/.../tests/`):

| Class | Scope |
|-------|--------|
| `MerchantJourneyTest` | Single full flow (Login → Sign up UI → Sign up flow → OTP → Landing → Upload Documents) |
| `LoginPageTest` | Login page elements and Sign up link navigation |
| `SignupPageTest` | Signup page elements, mandatory asterisks, country dropdown |
| `OtpVerificationPageTest` | OTP verification page elements and flow |
| `LandingPageTest` | Landing page elements and interactions |
| `UploadDocumentsPageTest` | Upload Documents modal, dropdowns, Add Bank and Add Marketplace sections |
| `ForgotPasswordPageTest` | Forgot / Reset Password page elements |

**Run by flow or functionality (TestNG suite XMLs)**  
Suite files live in `src/test/resources/suites/`. Pass the suite name (path under `suites/`) to run that flow only:

```bash
mvn test -DsuiteXmlFile=suites/e2e-flow.xml
```

| Suite file | What runs |
|------------|-----------|
| `suites/e2e-flow.xml` | **End-to-end flow:** Login → Sign up → OTP → Landing → Upload Documents (single session) |
| `suites/login-only.xml` | Login page only |
| `suites/signup-only.xml` | Sign up page only |
| `suites/forgot-password-only.xml` | Forgot / Reset password page only |
| `suites/otp-only.xml` | OTP verification page only |
| `suites/landing-only.xml` | Landing page only (expects logged-in session) |
| `suites/upload-documents-only.xml` | Upload Documents modal + Add Bank + Add Marketplace (expects logged-in session) |
| `suites/all-tests.xml` | All test classes in parallel (default for `mvn test`); each class in its own thread |

You can run any suite independently whenever you want to validate a particular functionality or flow.

**Dynamic test selection by category (no XML)**  
Tests can be tagged with `@TestCategory(TestType.…)`. Run only those tests using `-DtestType` (no suite XML needed). Use `-Pall-tests` so all test classes are loaded before filtering:

```bash
# Single category (run all test classes, then filter by category)
mvn test -Pall-tests -DtestType=UI
mvn test -Pall-tests -DtestType=SMOKE
mvn test -Pall-tests -DtestType=REGRESSION
mvn test -Pall-tests -DtestType=FUNCTIONAL

# Multiple categories (OR)
mvn test -Pall-tests -DtestType=UI,SMOKE
mvn test -Pall-tests -DtestType=UI,SANITY,REGRESSION

# No -DtestType → run all tests
mvn test -Pall-tests
```

Without `-Pall-tests`, only the default suite runs (e.g. MerchantJourneyTest), then category filter is applied. Categories: `UI`, `FUNCTIONAL`, `API`, `SMOKE`, `SANITY`, `REGRESSION`, `SLOW`. Only tests (or their class) annotated with at least one matching category run when `testType` is set. Add new categories in `TestType` enum and tag tests with `@TestCategory({TestType.UI, TestType.SANITY})`. See `testconfig/` package.

**Reporting (TestNG runs)**  
Every TestNG run produces a **formatted HTML report** (ExtentReports Spark):

- **Location:** `target/extent-reports/extent-report.html` (or `REPORT_DIR/extent-report.html` if `REPORT_DIR` is set).
- **Heading:** "Fincobox UI Automation – Test Execution Report" with execution summary.
- **Contents:** Dashboard; **one row per test method** (e.g. each `@Test` in every class), so you see all individual tests that ran; **categories** by class name for filtering; **total execution time** (suite-level); **per-test execution time**; **environment details** (OS, Java, browser from `BROWSER` env, environment, CI/CD); **screenshots on failure**; **exception stack traces**; **retry attempt** when applicable.
- **Step-level logging:** Journey and flow tests call `ReportUtils.logStep("message")` so the report shows detailed steps (e.g. "Login page UI verified", "Upload Documents modal opened") under each test. You can add more in tests with `ReportUtils.logStep("...")` or `ReportUtils.logPass("...")`.
- **CI/CD:** Set `REPORT_DIR` to your artifact path; report is self-contained (offline mode) for viewing in CI UIs.
- Open the HTML file in a browser after `mvn test` or `mvn test -DsuiteXmlFile=suites/...` to view results.

- If you see *"Unable to find CDP implementation matching 145"*: your Chrome is newer than the Selenium devtools module in use; it is safe to ignore for basic automation.

### Runner (full flow)

**Web (default):**

1. Build and serve the app (e.g. `npm run build && npm run preview`).
2. From repo root:
   ```bash
   cd ui-automation
   mvn compile exec:java -Dexec.mainClass="com.fincobox.uiautomation.UiAutomationRunner"
   ```
   Or set env and run:
   ```bash
   export BASE_URL=http://localhost:4173
   mvn compile exec:java -Dexec.mainClass="com.fincobox.uiautomation.UiAutomationRunner"
   ```
   **Browser visibility:** By default the browser window is visible (non-headless). Set `HEADLESS=true` for CI or when you don't need to watch the run.
   **Parallel run:** Set `RUN_PARALLEL=true` to run UI tests on one thread and Functional tests (including flows, signup/login) on another; two browser windows open and results are merged into one report.

**Android / iOS:**

1. Start Appium server (e.g. `appium`).
2. Start emulator/simulator and install the app (or set app path in config/env).
3. Run with platform:
   ```bash
   export PLATFORM=android
   export ANDROID_APP=/path/to/app.apk
   export APPIUM_URL=http://127.0.0.1:4723
   mvn compile exec:java -Dexec.mainClass="com.fincobox.uiautomation.UiAutomationRunner"
   ```
   For iOS use `PLATFORM=ios`, `IOS_APP`, etc.

## Output

**TestNG runs (mvn test):**
- **Extent report:** `target/extent-reports/extent-report.html` (or `REPORT_DIR/extent-report.html`) – formatted dashboard, test list, pass/fail/skip, screenshots on failure. Open in a browser for a readable summary.

**Legacy runner (exec:java UiAutomationRunner):**
- **Report directory** (default: `../ui-automation-reports` from `ui-automation`, or `REPORT_DIR`):
  - **extent-report-latest.html** – Extent Reports HTML (test steps, logs, screenshots for failures).
  - **report-latest.html** – Simple HTML table of all assertions with screenshot links for failures.
  - **results-latest.json** – Machine-readable results for baseline comparison.
  - **screenshots/** – PNG screenshot for each failed assertion (and mandatory-field failure).

## Logging

SLF4J is used at critical points: startup, config paths, loading inventory, each page navigation, assertion pass/fail, mandatory-field checks, and report write. Use default SLF4J level (INFO) or set `org.slf4j.simpleLogger.defaultLogLevel=debug` for more detail.

## Baseline comparison

After a green run on `main`, copy `ui-automation-reports/results-<timestamp>.json` to `ui-automation-reports/baseline-results.json`. Then run:

```bash
cd ui-automation
mvn exec:java -Dexec.mainClass="com.fincobox.uiautomation.BaselineCompare"
```

Regressions are written to `ui-automation-reports/regression-report.json` and printed to the console.
