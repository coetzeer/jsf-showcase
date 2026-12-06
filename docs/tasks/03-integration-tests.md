# 03 - Integration tests

**Source:** TASKS_REMAINING section 5, ADR 0005 (integration layer, ~20%).

## Current state

- No `@SpringBootTest` anywhere.
- No `*IntegrationTest` / `*IT` classes exist, so failsafe has nothing to run.
- The parent POM already declares `maven-failsafe-plugin` 3.2.5 with includes `**/*IT.java` and `**/*IntegrationTest.java`, bound to `integration-test` and `verify`. Wiring exists; tests do not.
- No `integration-tests` / `all-tests` Maven profile exists (`pom.xml` has only module-selection profiles), although README lines 186 and 189 document `./mvnw verify -Pintegration-tests` and `-Pall-tests`. Those commands fail as written.
- ADR 0005 and DESIGN.md say Testcontainers + PostgreSQL. The project uses H2 (ADR 0004), so the ADR is out of date.

## Decisions to record first

- [ ] Update ADR 0005 to H2 (ADR 0004 supersedes Testcontainers for this project), or write ADR 0007 superseding it. Decide whether Testcontainers is kept for a future Postgres profile.

## Tasks

- [ ] Add an `integration-tests` profile to the parent POM (or drop the README flag) so `-Pintegration-tests` resolves
- [ ] Keep unit tests on `*Test.java` and integration tests on `*IT.java` so surefire and failsafe do not overlap
- [ ] Create `src/test/resources/application-test.properties` (H2) for `jsf-mojarra` and `jsf-myfaces`
- [ ] `@SpringBootTest(webEnvironment = RANDOM_PORT)` smoke test: context loads and `/dashboard.xhtml` returns 200 (use `TestRestTemplate`)
- [ ] Task CRUD through the bean layer against the real H2 context: create via quick-add, read on task-detail, update, delete
- [ ] List and tag CRUD through `ListBean` against real repositories
- [ ] Kanban status transition persists `status` and `position`
- [ ] BuJo daily and monthly date navigation returns the expected entries for seeded data
- [ ] Filter combinations (tag only, list only, status only, date range, all four) against seeded data, including empty result
- [ ] Repeat the smoke test for the vendor galleries (galleries are in scope; full-app vendor modules depend on task 01)

## Acceptance

- `./mvnw verify -Pintegration-tests -pl jsf-mojarra` passes without Docker.
- README test commands match the profiles that actually exist.
