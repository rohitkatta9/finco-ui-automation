# UI Automation Framework – Versioning and Release

This document describes how we version the UI automation framework and how to push releases to GitHub.

## Version scheme

- **Format:** Semantic versioning `MAJOR.MINOR.PATCH` (e.g. `1.0.0`, `1.1.0`).
- **Source of truth:** `pom.xml` → `<version>1.0.0</version>`.
- **Git tags:** Release tags use the form `vX.Y.Z` (e.g. `v1.0.0`).

## When to bump

- **PATCH (1.0.0 → 1.0.1):** Bug fixes, small improvements, dependency updates, docs-only changes.
- **MINOR (1.0.0 → 1.1.0):** New features (e.g. new page tests, new browser support), non-breaking changes.
- **MAJOR (2.0.0):** Breaking changes (e.g. config/env renames, removal of APIs, inventory format changes).

## Steps to push and create a release

### 1. Prepare the repo

From the **repository root** (this repo root, which contains `ui-automation/` and `docs/automation/`):

```bash
# Ensure you're on the branch you want to push (e.g. add-jenkins-ui-automation or main)
git status
git branch

# Ignore build/report dirs (already in .gitignore)
# Verify nothing sensitive is staged:
git diff --cached
```

### 2. Stage and commit

```bash
# Stage all UI automation and related changes
git add .gitignore
git add docs/automation/
git add ui-automation/

# Optional: stage only ui-automation if other changes should be separate
# git add ui-automation/

git status
git commit -m "chore: framework v1.0.0 – multi-browser, parallel tests, Extent reporting"
```

Use a commit message that reflects what this release contains (see CHANGELOG.md).

### 3. Push branch to GitHub

```bash
git push -u origin main
```

### 4. Tag the release

After the commit you want to mark as the release is on the remote:

```bash
git tag -a v1.0.0 -m "UI Automation framework v1.0.0"
git push origin v1.0.0
```

To tag an existing commit:

```bash
git tag -a v1.0.0 <commit-hash> -m "UI Automation framework v1.0.0"
git push origin v1.0.0
```

### 5. For future releases

1. Bump `<version>` in `ui-automation/pom.xml`.
2. Update `ui-automation/CHANGELOG.md` with the new version and changes.
3. Commit, push branch, then create and push a new tag (e.g. `v1.1.0`).

## Quick reference

| Action              | Command |
|---------------------|--------|
| See current version | `grep '<version>' ui-automation/pom.xml` |
| List tags           | `git tag -l 'v*'` |
| Delete local tag    | `git tag -d v1.0.0` |
| Delete remote tag   | `git push origin --delete v1.0.0` |
