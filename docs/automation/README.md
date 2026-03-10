# UI Automation config (platform-agnostic: Web, Android, iOS)

- **ui-inventory.yaml** – Merchant (borrower) portal pages and elements. Each page can have **enabled** (true/false); when false, the page is skipped in inventory runs. Each element can have **testType** (UI, Functional, Non-Functional) for suite filtering. For mobile, optional **ui-inventory-android.yaml** and **ui-inventory-ios.yaml** are used when present.
- **mandatory-fields.yaml** – Mandatory fields per page for merchant.
- **flows.yaml** – Navigation/functional tests (e.g. click "Sign up now" → assert signup page). Each flow has **testType** (default Functional).
- **admin/** – Admin portal (Django) inventory: **ui-inventory.yaml** and **mandatory-fields.yaml** for login and Leads. Used by the admin Jenkins job with `INVENTORY_DIR=docs/automation/admin`.
- **automation-config.yaml** (optional) – Platform and capabilities; see **automation-config.yaml.example**. Env vars override.

**Run by test type:** set env **TEST_TYPES** to a comma-separated list (e.g. `TEST_TYPES=UI,Functional`) to run only those types. Omit to run all.

**Browser and parallel:** **HEADLESS** defaults to false (browser visible). Set `HEADLESS=true` for CI. **RUN_PARALLEL=true** runs UI tests on one thread and Functional tests on another (two browsers); results are merged into one report.

Selectors support prefixes: `id:`, `accessibilityId:`, `name:`, `text=`, `xpath:`; default is CSS (web) or XPath (mobile).

Reports go to `ui-automation-reports/`. See `ui-automation/README.md` for running and **docs/JENKINS.md** for Jenkins (merchant vs admin jobs).

---

**Signup and login flows**

- **RUN_SIGNUP_FLOW=true** – **Run signup (create new user):** open `/signup`, fill all fields (email `rohitbarq+<10 digits>@gmail.com`, company type first option, all three checkboxes), click Send OTP, **wait 30 seconds for manual OTP entry** (script does not enter OTP). Signup password: **Test@123**. (until dev adds hardcoded OTP), then save credentials to **test-credentials.yaml** under `signupGenerated`.
  - Example: `export RUN_SIGNUP_FLOW=true BASE_URL=http://localhost:4173` then run the runner. Reset password (forgot/reset) flows are not run unless **RUN_FORGOT_PASSWORD_FLOW** / **RUN_RESET_PASSWORD_FLOW** are set.
- **RUN_LOGIN_FLOW=true** – Run login: load credentials from **test-credentials.yaml** (prefer `signupGenerated`, else `testMerchantForLogin`), open `/login`, fill email/password, submit, then assert landing (redirect away from login; URL contains `/home`, `/dashboard`, `/otp`, or `/verify`).

**Test credentials**

- Copy **test-credentials.yaml.example** to **test-credentials.yaml** in the same directory (e.g. `docs/automation/` or `INVENTORY_DIR`). Do not commit `test-credentials.yaml`.
- **testMerchantForLogin** – Pre-created merchant (email/password) for sign-in–only runs (e.g. when you want to start from login without running signup).
- **signupGenerated** – Filled automatically by the runner after a successful signup so the same user can be used for login and landing checks.

**Passwords**

- **Signup:** `Test@123` (used when creating a new user via RUN_SIGNUP_FLOW).

**Reset password page**

- Reset password **functionality** (forgot flow, reset flow, OTP submit) has been removed. The **Reset password page** remains in the inventory with **enabled: false** (UI element definitions only; no navigation or flow tests run for it).
