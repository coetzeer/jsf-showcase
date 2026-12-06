# 06 - Documentation and polish

**Source:** TASKS_REMAINING section 8.

## Missing files

- [ ] `CONTRIBUTING.md` — branching, commit style, PR process, test commands (`make test`, `make start`, `make stop`; the Makefile has no `start-all` or `build` target)
- [ ] `docs/COMPONENT_CONVERSION_GUIDE.md` — PrimeFaces → BootsFaces / ButterFaces / ICEfaces mapping. Only worth writing for the components that actually exist in each library (see task 01 findings); otherwise it documents mappings that don't work
- [ ] `docs/MODULE_COMPARISON.md` — feature matrix, dependency versions, known limitations per module. Use the table in `docs/DESIGN.md` as the source

## Stale content to correct

- [ ] `README.md:155` lists "Testcontainers + PostgreSQL (integration)" — code uses H2 (ADR 0004)
- [ ] `README.md:185-190` documents `./mvnw verify -Pintegration-tests` and `-Pall-tests`; those profiles do not exist (see task 03)
- [ ] `docs/DESIGN.md:115` says "PostgreSQL for production"; no Postgres config exists
- [ ] `docs/DESIGN.md:177-180` Testing Strategy says Testcontainers
- [ ] `docs/DESIGN.md:184` Development Workflow step 1 says "PostgreSQL schema"
- [ ] `docs/DESIGN.md` module table still reads "full app pending" for the vendor modules; align with ADR 0006 and task 01 outcome
- [ ] `docs/adr/0005-full-test-pyramid.md` Testcontainers examples and `localhost:9090/jsf-mojarra/` URL (see task 04)
- [ ] `README.md` per-module run instructions: add ports, context paths, and `mvn spring-boot:run` commands per module

## Javadoc

- [ ] Class-level Javadoc on all 8 beans in each of the 5 full-app modules (currently 0 blocks in every bean)
- [ ] Method Javadoc on public bean methods that take or return domain state (`migrateTask`, `completeCloseDay`, `onTaskDrop`, `saveTask`)

## Acceptance

- `grep -ri 'testcontainers\|postgres' README.md docs/` returns only the ADR that records the decision to drop them.
- Every file listed in TASKS_REMAINING section 8 exists or is explicitly closed as not needed.
