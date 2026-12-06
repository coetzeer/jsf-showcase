# 02 - TODOME feature gaps (Mojarra and MyFaces)

Mojarra (`jsf-mojarra`) and MyFaces (`jsf-myfaces`) are the two full
implementations. They share the same view and bean shape. Gaps below were
found by inspecting the code; the MyFaces list mirrors Mojarra unless noted.

## Monthly Log (DESIGN.md "Monthly Log")

Design calls for: vertical timeline, **Promoted Focus** summary,
**Critical Path** items, **Waiting Room**. Current `bujo/monthly.xhtml` has only a
"Future Log" section.

- [ ] Add Promoted Focus section (tasks with `Horizon.MONTHLY` / promoted status)
- [ ] Add Critical Path section (P1 items in the month)
- [ ] Add Waiting Room section (`Status.BLOCKED` items)
- [ ] Add vertical timeline grouping by day (DESIGN.md: "entries grouped by day")
- [ ] Unit tests for each new section's bean method in `BujoBeanTest`

## Migration service (DESIGN.md "MigrationService (Promote/Demote/Close Day)")

Design calls for a `MigrationService`. The logic exists inline in
`BujoBean.migrateTask / migrateToTomorrow / promoteToMonthly / completeCloseDay`
and `TaskBean.migrateTask`, with no separate service class and no demote path.

- [ ] Extract a `MigrationService` (`@Service`) with `closeDay`, `migrateToTomorrow`, `promoteToMonthly`, `demoteToDaily`
- [ ] Implement **Demote**: pull a MONTHLY task down into the Daily/Weekly log (none exists today)
- [ ] `BujoBean` and `TaskBean` delegate to the service; remove duplicated status logic
- [ ] Unit tests for `MigrationService` covering each transition and the `MIGRATED` status invariant
- [ ] Confirm Close Day discards vs. migrates vs. promotes as the design describes

## Activity log

`ActivityLog` entity exists, and `task-detail.xhtml` / `kanban.xhtml` mention activity, but no
bean writes an `ActivityLog` row on task changes.

- [ ] Write an `ActivityLog` entry on create, status change, priority change, and migration
- [ ] Render the activity history in `task-detail.xhtml`
- [ ] Repository query `findByTaskIdOrderByCreatedAtDesc` plus test

## Kanban

- [ ] Verify drag-drop persists `position` and `status` (KanbanBean `onTaskDrop`) with an integration test (see task 03)

## Lists

- [ ] Shared list flag (`isShared`) is on the entity but the lists UI has no toggle to set it
- [ ] Archive is present in the UI; confirm it hides archived lists from the sidebar and the list picker

## Dashboard / Filters

- [ ] Smart filters in `filters.xhtml` (High Priority Bugs, Due This Week, Assigned to Me) are present as labels; verify each maps to a repository query, not a placeholder
- [ ] Tag filter (`tags`) — confirm it filters server-side (`findAllFiltered`), not only in the view

## Parity

- [ ] Port every item above to `jsf-myfaces` (Spring DI variant) so the two full apps match
- [ ] Add a parity check: a short script that diffs the list of `.xhtml` files and bean method names between the two modules

## Acceptance

- Each Monthly Log section renders with seeded data on `/bujo/monthly.xhtml`.
- `MigrationService` is the only place that changes `Status` for migration/promotion.
- A task edit produces an `ActivityLog` row visible on task-detail.
