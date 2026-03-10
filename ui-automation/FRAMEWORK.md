# Test Automation Framework – Architecture

Industry-grade design for Web (Selenium), extensible to Mobile (Appium), API, and Performance. Parallel-safe, CI/CD-ready, runner-agnostic (TestNG as execution layer only).

---

## 1. Layered Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│  Test Layer (intent + assertions only)                           │
│  *Test, *PageTest, MerchantJourneyTest                           │
├─────────────────────────────────────────────────────────────────┤
│  Page Object Layer (POM)                                         │
│  BasePage, LoginPage, SignupPage, …                              │
├─────────────────────────────────────────────────────────────────┤
│  Utilities (waits, windows, frames, alerts)                     │
│  WaitUtils, WindowUtils, FrameUtils, AlertUtils                  │
├─────────────────────────────────────────────────────────────────┤
│  Driver Lifecycle (ThreadLocal)                                  │
│  DriverManager                                                    │
├─────────────────────────────────────────────────────────────────┤
│  Driver Creation                                                 │
│  DriverFactory (Web / Android / iOS)                             │
├─────────────────────────────────────────────────────────────────┤
│  Configuration                                                   │
│  ConfigManager (env, properties, YAML)                           │
└─────────────────────────────────────────────────────────────────┘
```

---

## 2. Components

### 2.1 ConfigManager (`config.ConfigManager`)

- **Role:** Single source for runtime configuration.
- **Resolution order:** System properties → environment variables → config file (YAML/properties).
- **Usage:** `ConfigManager.create()`; then `getBaseUrl()`, `getString(key, default)`, `getInt()`, `getBoolean()`, `getAutomationConfig()`.
- **Thread-safe:** Stateless factory; returned instance is used per test/thread.
- **CI/CD:** Env vars (e.g. `BASE_URL`, `HEADLESS`, `PLATFORM`) override file config.

### 2.2 DriverFactory (`DriverFactory`)

- **Role:** Creates WebDriver instances (Web: Chrome; Mobile: Appium).
- **Input:** `AutomationConfig` + page load timeout.
- **Output:** `WebDriver` (ChromeDriver / AndroidDriver / IOSDriver).
- **Extensibility:** New platforms = new branch in factory or separate factory implementation.

### 2.3 DriverManager (`driver.DriverManager`)

- **Role:** Holds driver and wait per thread; manages lifecycle.
- **ThreadLocal:** Each thread has its own `WebDriver` and `WebDriverWait` → **parallel execution safe**.
- **API:** `init(config, timeoutSeconds)`, `getDriver()`, `getWait()`, `quit()`.
- **Lifecycle:** Test (or listener) calls `init()` in setup and `quit()` in teardown.

### 2.4 Page Object Model (POM)

- **BasePage:** Receives driver, wait, baseUrl, platform, inventory; provides `byKey()`, `navigateTo()`, `waitForVisible()`, `click()`, `isDisplayedByKey()`, `scrollIntoViewAndClick()`.
- **Concrete pages:** LoginPage, SignupPage, OtpVerificationPage, LandingPage, UploadDocumentsPage, AddBankFormPage, AddMarketplaceFormPage, ForgotPasswordPage.
- **Locators:** Resolved from inventory (YAML) via `byKey(elementKey)`; no raw selectors in tests.

### 2.5 Utility Layer (`utils.*`)

- **WaitUtils:** `waitForVisible(driver, by, timeout)`, `waitForClickable`, `waitForCondition`, `waitForUrlContains`, etc.
- **WindowUtils:** `getCurrentWindowHandle`, `switchToWindow`, `switchToNewWindow`, `maximize`, `fullscreen`.
- **FrameUtils:** `switchToFrame(index|name|element)`, `switchToDefaultContent`, `switchToParentFrame`.
- **AlertUtils:** `waitForAlert`, `acceptAlert`, `dismissAlert`, `getAlertText`, `sendKeysToAlert`.

All take `WebDriver` (or explicit timeout); no TestNG or runner dependency.

### 2.6 Test Layer

- **Role:** Only test intent and assertions; no driver creation, no raw Selenium in test methods where avoidable.
- **BaseTest:** Uses ConfigManager and DriverManager; provides `driver`, `wait`, `baseUrl`, `config`, `inventory`, `assertPageElements()`.
- **Tests:** Compose page objects and helpers; call `assertPageElements(pageId, route, runAllElements)` and TestNG assertions.

---

## 3. Parallel Execution

- **DriverManager** uses ThreadLocal → each thread has its own driver.
- **ConfigManager** creation is stateless; config dir and env are read once per test.
- **No static mutable driver**; tests do not share browser state.

---

## 4. CI/CD Readiness

- **Configuration:** Env vars override file (e.g. `BASE_URL`, `HEADLESS`, `PLATFORM`, `INVENTORY_DIR`).
- **No hardcoded paths:** Config dir resolved from `INVENTORY_DIR` or `user.dir`.
- **Runner:** TestNG; suite XMLs for different scopes (full journey, login-only, signup-only, etc.).
- **Filtering:** `-Dtest.types=UI` or `Functional` or `UI,Functional` to run only those assertion types.

---

## 5. Extensibility

| Extension       | Where to extend |
|----------------|-----------------|
| **Mobile**     | DriverFactory (existing Appium branches); add capabilities via ConfigManager / AutomationConfig. |
| **API testing**| New layer (e.g. `api.*`) with HTTP client; reuse ConfigManager for base URL and flags. |
| **Performance**| New layer (e.g. `perf.*`) or separate module; reuse ConfigManager for env and targets. |
| **New browser**| DriverFactory: new case + options; ConfigManager or AutomationConfig for browser-specific opts. |

---

## 6. Package Layout

```
com.fincobox.uiautomation
├── config
│   └── ConfigManager
├── driver
│   └── DriverManager
├── utils
│   ├── WaitUtils
│   ├── WindowUtils
│   ├── FrameUtils
│   └── AlertUtils
├── pages
│   ├── BasePage
│   └── *Page
├── report
│   ├── ExtentReportManager
│   ├── ExtentTestNGListener
│   └── ReportUtils
├── AutomationConfig, DriverFactory, InventoryLoader, Platform, SelectorHelper, ...
└── (existing helpers: InteractionHelper, SignupFlow, ...)
```

Tests live in `src/test/...` and use the above; TestNG is the only runner dependency in the test layer.

---

## 7. Reporting (ExtentReports)

Reporting is **listener-driven**; no reporting logic inside test classes.

### 7.1 Design

| Requirement | Implementation |
|-------------|----------------|
| **HTML report** | ExtentReports 5 + ExtentSparkReporter → single HTML file |
| **Execution summary** | Dashboard with pass/fail/skip counts; **total execution time** in system info |
| **Per-test time** | Listener records start in `onTestStart`, logs "Execution time: X.XXs" in `onTestSuccess` / `onTestFailure` / `onTestSkipped` |
| **Environment details** | OS, Java, Browser/Device, Environment (BASE_URL or UAT), CI/CD flag – set in `ExtentReportManager.getExtent()` from env/system props |
| **Screenshot on failure** | `ExtentTestNGListener.onTestFailure()` captures from `BaseTest.getDriver()`, attaches base64 to report |
| **Step-level logging** | `ReportUtils.logStep(message)` / `logPass()` – optional; delegates to thread-local current test |
| **Exception stack traces** | `test.fail(throwable)` – ExtentReports renders full stack in report |
| **Retry information** | Listener reads `getMethod().getCurrentInvocationCount()`; appends "[Retry attempt N]" to test description when > 1 |
| **Thread-safe** | Single `ExtentReports` instance; `ThreadLocal<ExtentTest>` and `ThreadLocal<Long>` for current test and start time |
| **CI/CD** | `REPORT_DIR` for artifact path; offline mode attempted so report works without CDN |

### 7.2 Components

- **ExtentReportManager:** Singleton `ExtentReports` + Spark reporter, suite start time, `formatDuration()`, thread-local current test. No TestNG dependency.
- **ExtentTestNGListener:** `IExecutionListener` + `ITestListener`; creates test nodes, logs duration/retry, captures screenshot on failure, flushes with total time.
- **ReportUtils:** Optional step logging – `logStep(message)`, `logPass(message)`; no Extent API in test code.

### 7.3 Report location

- Default: `target/extent-reports/extent-report.html`
- Override: `REPORT_DIR` environment variable (e.g. CI artifact directory).
