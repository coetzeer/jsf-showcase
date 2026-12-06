# 04 - Playwright UI tests

**Source:** TASKS_REMAINING section 6, ADR 0005 (UI layer, ~10%).

## Current state

- No `e2e-tests/` directory, no `playwright.config.ts`, no `package.json`.
- Playwright is not a dependency in any POM.
- ADR 0005's Java-based example (`@PlaywrightTest`, `localhost:9090/jsf-mojarra/`) does not match the real URLs (`/dashboard.xhtml`, context path `/jsf-mojarra`). Fix the ADR example when implementing.

## Tasks

- [ ] Decide language: TypeScript Playwright (per TASKS_REMAINING) or `playwright-junit5` (per ADR 0005). Record the choice in ADR 0005.
- [ ] Scaffold `e2e-tests/` with `playwright.config.ts`, projects for chromium/firefox/webkit, `baseURL` from env (default `http://localhost:9090/jsf-mojarra`)
- [ ] Dashboard smoke: page loads, quick-add visible, three priority sections, tomorrow preview
- [ ] Navigation: sidebar reaches Dashboard, Lists, Kanban, Filters, Daily, Monthly, Settings; active item highlighted
- [ ] Quick-add creates a task that appears in the correct priority section
- [ ] Kanban drag from OPEN to IN_PROGRESS updates the card's column after reload
- [ ] Settings tabs switch; list dialog opens and closes
- [ ] Mobile viewport 375x667: sidebar collapses, tables scroll horizontally
- [ ] Theme change in Settings → General persists across reload
- [ ] Wire into CI as a separate job, nightly or on tags only (not on every push)

## Dependencies

- Task 03 smoke tests should run first so the app context is known-good.
- Blocked for the vendor modules until task 01 is decided.

## Acceptance

- `npx playwright test` in `e2e-tests/` passes against a running `jsf-mojarra`.
- CI job runs and uploads the HTML report on failure.
