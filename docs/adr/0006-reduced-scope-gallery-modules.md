# ADR 0006: Reduced-Scope Native Component Galleries for BootsFaces, ButterFaces and ICEfaces

## Status
Accepted (supersedes the "convert the full Orchestra app" plan for these three vendors)

## Context

The showcase started with five modules. Two of them — `jsf-mojarra` and `jsf-myfaces` — implement the full "Orchestra" application on PrimeFaces 14. The other three — `jsf-bootsfaces`, `jsf-butterfaces` and `jsf-icefaces` — were created by copying the PrimeFaces views and swapping only the XML namespace.

That approach does not work:

- The copied views still contain PrimeFaces tags (`p:dataTable`, `p:dialog`, `p:commandButton`, …) while each vendor uses its own namespace and component model.
- Several PrimeFaces components have no direct equivalent in the vendor library (for example BootsFaces has no `dataList`, `modalPanel`, `fileUpload` or `inputNumber`; ButterFaces has no `commandButton`, `dataTable`, `tabView` or `remoteCommand`; ICEfaces has no `dataList`, `commandLink`, `checkBox` or `remoteCommand`).
- The three vendor modules also use JSF 2.3 / `javax` while the working Mojarra module uses Jakarta Faces 4 / `jakarta`, so a straight tag rename is not enough.
- Converting the entire application would require re-designing the UI around each library's actual capabilities, which is a much larger effort than demonstrating the library.

We still want the showcase to prove that each vendor library works in a runnable Spring Boot application.

## Decision

Keep the two PrimeFaces modules (`jsf-mojarra`, `jsf-myfaces`) as the full "Orchestra" application. Add three **reduced-scope gallery modules** alongside the existing vendor modules:

| New module | Vendor library | Stack | Port | Context path |
|------------|----------------|-------|------|--------------|
| `jsf-bootsfaces-reduced-scope` | BootsFaces 1.5.0 | Spring Boot 2.7.18, Mojarra 2.3.x via JoinFaces 4.7.12, Spring DI | 9192 | `/jsf-bootsfaces-reduced-scope` |
| `jsf-butterfaces-reduced-scope` | ButterFaces 3.5.0 | Spring Boot 2.7.18, MyFaces via JoinFaces 4.7.12, Spring DI | 9193 | `/jsf-butterfaces-reduced-scope` |
| `jsf-icefaces-reduced-scope` | ICEfaces ACE 4.3.0 | Spring Boot 2.7.18, Mojarra 2.3.x via JoinFaces 4.7.12, Spring DI | 9194 | `/jsf-icefaces-reduced-scope` |

Each gallery:

- Renders a single `gallery.xhtml` page built from **native library components** (mixed with standard `h:` components where the library has no equivalent).
- Uses an in-memory `GalleryBean` with a small task list. There is no JPA, no H2 and no database, because persistence is already demonstrated by the full modules and would only add noise.
- Is managed by **Spring DI** (`@Component` + `@SessionScope`) for all three modules. This keeps the reduced-scope modules consistent and avoids requiring Weld on top of JoinFaces 4.x.
- Omits `web.xml` and relies on JoinFaces auto-configuration. `index.html` in `src/main/resources/static` redirects to `gallery.xhtml`.
- Is registered in the parent POM via individual profiles, a combined `reduced-scope` profile, and `all-modules`.

The original `jsf-bootsfaces`, `jsf-butterfaces` and `jsf-icefaces` modules are **left untouched**. They remain in the repository as the starting point for a future full conversion, but the documented guidance for them is now "do not execute the old bulk-conversion plan as written".

## Alternatives Considered

### Option A: Convert the full application in the existing vendor modules (rejected)
- Pros: one consistent Orchestra implementation per stack.
- Cons: high effort; depends on components the libraries do not provide; the copied views are already broken and would need a redesign, not a rename.

### Option B: Replace the vendor modules entirely (rejected)
- Pros: no duplicate modules.
- Cons: throws away the existing module scaffolding and makes the repository history and comparison less clear. The user wants to keep the originals for later.

### Option C: Add reduced-scope galleries and keep the originals (selected)
- Pros: each vendor library gets a small, runnable, honest demonstration; the full Orchestra app stays on the two best-supported PrimeFaces modules; the originals remain available for a later, deliberate conversion.
- Cons: the repository now has eight modules, and the three vendor libraries are demonstrated on a smaller surface than PrimeFaces.

## Consequences

### Positive
- Every module in the reactor builds and, for the galleries, boots and serves a page.
- The component galleries document which native components actually exist and how their APIs differ from PrimeFaces.
- The full application is not compromised by partially-converted vendor views.
- `mvn -Preduced-scope` builds only the three galleries, which is fast.

### Negative
- The three original vendor modules still do not implement Orchestra and are not runnable as full applications. This is explicit and intentional until they are addressed.
- The reduced-scope modules duplicate a small amount of model/bean code. That duplication is accepted for the same isolation reasons as ADR 0001.
- Because Spring Boot 2.7 / Spring Framework 5.3 cannot read Java 27 class files, the three reduced-scope modules compile to **Java 21 bytecode** while still running on the Java 27 JDK. This is a module-local compiler setting, not a change to the project-wide Java 27 baseline.
- ICEfaces needs the full `jsf-spring-boot-starter` (not just `mojarra-spring-boot-starter`) so that `joinfaces-autoconfigure` registers `FacesServlet`.

## Implementation Notes

- Versions: BootsFaces 1.5.0, ButterFaces 3.5.0, ICEfaces ACE 4.3.0, JoinFaces 4.7.12, Spring Boot 2.7.18.
- Namespaces: `http://bootsfaces.net/ui`, `http://butterfaces.org/components`, `http://www.icefaces.org/icefaces/components`, standard JSF `http://xmlns.jcp.org/jsf/{html,core,facelets}`.
- BootsFaces `b:progressBar` and `b:badge` require a `String` value, so the bean exposes `completionPercentText`.
- ButterFaces modals are opened with `butter.modal.open('id')`.
- ICEfaces components use nested `<ace:ajax execute="..." render="..."/>` instead of PrimeFaces `process`/`update`.
- Dockerfiles and Makefile targets follow the same conventions as the full modules, using ports 9192–9194.

## References

- ADR 0001: Multi-Module Maven Architecture
- ADR 0003: CDI Provider Selection Per Module
- `docs/TASKS_REMAINING.md` §1–3: the old bulk-conversion plan, now marked as superseded
- `docs/DESIGN.md`: module matrix and reduced-scope section
