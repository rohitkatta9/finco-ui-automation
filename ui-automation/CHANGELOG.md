# Changelog

All notable changes to the UI Automation framework are documented here. The version in `pom.xml` is the source of truth.

## [1.0.0] – 2026-03-10

### Added

- **Multi-browser support:** Chrome (default), Firefox, and Safari via `BROWSER` env or `automation-config.yaml` (`browser` / `web.browser`).
- **Parallel test execution:** Suite `all-tests.xml` runs with `parallel="classes"` and `thread-count="4"`. Default `mvn test` runs full suite.
- **Extent report improvements:** One row per test method; categories by class; step-level logging in `MerchantJourneyTest` (e.g. "Login page UI verified", "Upload Documents modal opened").
- **Upload Documents as single page:** Add Bank and Add Marketplace handled inside `UploadDocumentsPage` and `UploadDocumentsPageTest` (no separate page/test classes).
- **Versioning and release docs:** `VERSIONING.md` and this `CHANGELOG.md` for future releases.

### Changed

- Default `mvn test` now runs `suites/all-tests.xml` (all test classes) instead of only `MerchantJourneyTest`.
- ExtentReportManager shows browser from `BROWSER` env in system info.
- README updated for browser selection, parallel runs, and report details.

### Technical

- `AutomationConfig`: new `browser` field; `DriverFactory`: `createChromeDriver`, `createFirefoxDriver`, `createSafariDriver`.
- TestNG suite `all-tests.xml`: `parallel="classes"` and `thread-count="4"`.
- ExtentTestNGListener: `assignCategory(className)` for each test.

---

Use the format above for future entries. Under each version use **Added**, **Changed**, **Fixed**, **Removed**, or **Technical** as needed.
