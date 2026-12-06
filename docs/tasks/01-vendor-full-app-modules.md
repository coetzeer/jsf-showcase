# 01 - Vendor full-app modules render unresolvable tags

## Problem

`jsf-bootsfaces`, `jsf-butterfaces` and `jsf-icefaces` were converted by changing
only the XML namespace of the PrimeFaces views. The views still use component
names that do not exist in the vendor library. Verified against the tag
descriptors inside the jars in `~/.m2`:

| Module | Library | Tags used but not in library |
|--------|---------|------------------------------|
| jsf-bootsfaces | bootsfaces-1.5.0 | `b:dataList` (14), `b:modalPanel` (8), `b:autoComplete` (3), `b:calendar` (2), `b:dataGrid` (1), `b:fileUpload` (1), `b:inputNumber` (1) |
| jsf-butterfaces | components-3.5.0 | `b:commandButton` (28), `b:dataList` (14), `b:selectBooleanCheckbox` (13), `b:selectOneMenu` (13), `b:inputText` (5), `b:tab` (5), `b:dataTable` (2), `b:inputTextarea` (2), `b:remoteCommand` (2), `b:message` (1), `b:tabView` (1), `b:dataGrid` (1), `b:fileUpload` (1), `b:inputNumber` (1) |
| jsf-icefaces | icefaces-ace-4.3.0 | `ace:link` (21), `ace:dataList` (14), `ace:checkBox` (13) |

These modules cannot render their dashboard or settings pages. The reduced-scope
galleries (ADR 0006) replaced them as the runnable vendor demonstrations, but the
full-app modules are still in the reactor and still built by `-Pall-modules`.

Note: the `b:` prefix is shared by BootsFaces and ButterFaces, so both
`b:` tables must be checked against their own library, not each other.

## Decision needed (blocks the rest of this file)

Pick one and record it as an ADR (`docs/adr/0007-...`):

- **A. Retire** the three full-app vendor modules: remove from the parent POM,
  `Makefile`, `Dockerfile`s, CI matrix and README. Keep the galleries.
- **B. Re-scope** them: reduce the views to the components the vendor actually
  provides (same approach as the galleries) and document this as a gallery.
  This is essentially ADR 0006 applied to the full-app modules, so A is likely cleaner.

## Tasks

- [ ] Record the A/B decision in `docs/adr/0007-*.md` and get it approved
- [ ] If A: remove the three modules from `pom.xml` (`<modules>` and profile ids), `Makefile`, `.github/workflows/build-test.yml`, and per-module `Dockerfile`s
- [ ] If A: update `README.md`, `docs/DESIGN.md` (module table), and `docs/TASKS_REMAINING.md` to reflect removal
- [ ] If B: delete unresolvable tags from `jsf-*/src/main/webapp` and replace with gallery-supported components
- [ ] Verify `./mvnw clean package -Pall-modules -DskipTests` still succeeds
- [ ] Verify no `<[a-z]+:` tag in any remaining vendor `webapp` resolves to a missing library tag (script: compare `grep -rhoE '<(b|ace):[a-zA-Z]+'` against the `*.taglib.xml` `<tag-name>` lists)

## Acceptance

- Either the module is removed from the reactor with no dangling references, or every tag in its views resolves against the library descriptor and the page returns HTTP 200 on start.
