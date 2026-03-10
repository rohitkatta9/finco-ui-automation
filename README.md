# Fincobox UI Automation Framework

Platform-agnostic UI automation (Web, Android, iOS) using Selenium and Appium. TestNG-based, with Extent Reports, multi-browser support (Chrome, Firefox, Safari), and parallel execution.

## Repository layout

- **`ui-automation/`** – Maven project: page objects, tests, driver and config. Run tests from here.
- **`docs/automation/`** – Selector inventory (YAML), config examples, and flow definitions used by the framework.

## Quick start

```bash
cd ui-automation
mvn test
```

See **[ui-automation/README.md](ui-automation/README.md)** for requirements, browser selection (`BROWSER=firefox` / `BROWSER=safari`), suites, and reporting.

## Versioning

Releases are tagged (e.g. `v1.0.0`). See [ui-automation/VERSIONING.md](ui-automation/VERSIONING.md) and [ui-automation/CHANGELOG.md](ui-automation/CHANGELOG.md).
