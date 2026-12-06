# Open Tasks

Gap tasks derived from the audit in [`../TASKS_REMAINING.md`](../TASKS_REMAINING.md),
checked against `origin/main` (a65bd57) on 2026-12-06 and against the vendor
library jars in the local Maven repository.

Each file is one gap area. Items are checkboxes; close an item only when the
repo demonstrably satisfies it.

| # | File | Gap | Priority |
|---|------|-----|----------|
| 01 | [01-vendor-full-app-modules.md](01-vendor-full-app-modules.md) | Vendor full-app modules render unresolvable tags | High (decision) |
| 02 | [02-todome-feature-gaps.md](02-todome-feature-gaps.md) | Monthly Log sections, MigrationService, activity log, Mojarra/MyFaces parity | High |
| 03 | [03-integration-tests.md](03-integration-tests.md) | No `@SpringBootTest`, no `*IT` / failsafe wiring | Medium |
| 04 | [04-playwright-ui-tests.md](04-playwright-ui-tests.md) | No Playwright project | Medium |
| 05 | [05-stitch-design.md](05-stitch-design.md) | `.vscode/mcp.json` missing, no generated screens | Low |
| 06 | [06-docs-and-polish.md](06-docs-and-polish.md) | Missing CONTRIBUTING / conversion guide / module comparison, Javadoc, stale Testcontainers docs | Low |

## Closed (for reference)

- Reduced-scope galleries for BootsFaces, ButterFaces, ICEfaces (ADR 0006)
- Unit tests for entities, repositories and beans in all full-app modules
- Dockerfiles (8), Makefile, GitHub Actions workflow
- Entity, repository and bean scaffolding for all five full-app modules
