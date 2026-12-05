# JSF Showcase - Design Document

## Project Overview

A multi-module Maven project demonstrating various JSF implementations and UI component libraries with Spring Boot. Each module implements the same "Orchestra" todo application - a hybrid task management and productivity application combining structured Todoist-style project management with an intentional Bullet Journal (BuJo) workflow.

## Architecture

### Module Structure

```
jsf-showcase/
├── pom.xml                                  # Parent POM with dependency management
├── jsf-mojarra/                             # Spring Boot 4.0.0 + Mojarra 4.1.1 + PrimeFaces 14 + Weld 5.1.2 (port 9090)
├── jsf-myfaces/                             # Spring Boot 3.4.3 + MyFaces (JoinFaces 5.4.2) + PrimeFaces 14 + Spring DI (port 9091)
├── jsf-bootsfaces/                          # Spring Boot 2.7.18 + Mojarra (JoinFaces 4.7.12) + BootsFaces + Weld 3.1.9 (port 9092) — full app pending
├── jsf-butterfaces/                         # Spring Boot 2.7.18 + MyFaces (JoinFaces 4.7.12) + ButterFaces + Spring DI (port 9093) — full app pending
├── jsf-icefaces/                            # Spring Boot 2.7.18 + Mojarra 2.3.19 + ICEfaces ACE 4.3.0 + Weld 3.1.9 (port 9094) — full app pending
├── jsf-bootsfaces-reduced-scope/            # Native BootsFaces gallery + Spring DI (port 9192)
├── jsf-butterfaces-reduced-scope/           # Native ButterFaces gallery + Spring DI (port 9193)
└── jsf-icefaces-reduced-scope/              # Native ICEfaces ACE gallery + Spring DI (port 9194)
```

### Full Application vs. Reduced-Scope Galleries

The two PrimeFaces modules (`jsf-mojarra`, `jsf-myfaces`) implement the complete
"Orchestra" application described in this document. The three vendor modules
(`jsf-bootsfaces`, `jsf-butterfaces`, `jsf-icefaces`) still contain copied
PrimeFaces views and are **not** complete Orchestra implementations; they are
kept untouched for a later, deliberate conversion.

Because those vendor libraries do not provide many of the components the full
application needs, each vendor also has a **reduced-scope gallery** module. A
gallery is a single `gallery.xhtml` page that exercises the library's native
components against an in-memory task list. It is meant to prove that the stack
boots and that the components render; it is not a replacement for Orchestra.

| Gallery module | Vendor components demonstrated |
|----------------|-------------------------------|
| `jsf-bootsfaces-reduced-scope` | `b:dataTable`/`b:dataTableColumn`, `b:commandButton`/`b:commandLink`, `b:selectOneMenu`, `b:datepicker`, `b:progressBar`, `b:tabView`/`b:tab`, `b:modal`, `b:messages` |
| `jsf-butterfaces-reduced-scope` | `b:table`/`b:column`, `b:text`, `b:textArea`, `b:number`, `b:checkBox`, `b:calendar`, `b:labeledContainer`, `b:section`, `b:modalPanel`, `b:tooltip`, `b:commandLink` |
| `jsf-icefaces-reduced-scope` | `ace:dataTable`/`ace:column`, `ace:textEntry`, `ace:textAreaEntry`, `ace:simpleSelectOneMenu`, `ace:dateTimeEntry`, `ace:checkboxButton`, `ace:sliderEntry`, `ace:pushButton`, `ace:linkButton`, `ace:tabSet`/`ace:tabPane`, `ace:panel`, `ace:dialog`, `ace:progressBar` |

The galleries use Spring DI (`@Component` + `@SessionScope`), no JPA/H2, and no
`web.xml`; JoinFaces auto-configuration supplies the Faces servlet. Because
Spring Boot 2.7 cannot read Java 27 bytecode, the galleries compile to Java 21
bytecode while still running on the Java 27 JDK. See
[ADR 0006](adr/0006-reduced-scope-gallery-modules.md) for the full rationale.

### Technology Stack Summary

| Module | Spring Boot | JSF Implementation | UI Library | CDI Provider | Port |
|--------|-------------|-------------------|------------|--------------|------|
| jsf-mojarra | 4.0.0 | Mojarra 4.1.1 (Jakarta Faces 4.0) | PrimeFaces 14.0 | Weld 5.1.2 | 9090 |
| jsf-myfaces | 3.4.3 | MyFaces via JoinFaces 5.4.2 | PrimeFaces 14.0 | Spring DI | 9091 |
| jsf-bootsfaces | 2.7.18 | Mojarra 2.3.x via JoinFaces 4.7.12 | BootsFaces 1.5.0 | Weld 3.1.9 | 9092 |
| jsf-butterfaces | 2.7.18 | MyFaces via JoinFaces 4.7.12 | ButterFaces 3.5.0 | Spring DI | 9093 |
| jsf-icefaces | 2.7.18 | Mojarra 2.3.19 | ICEfaces ACE 4.3.0 | Weld 3.1.9 | 9094 |
| jsf-bootsfaces-reduced-scope | 2.7.18 | Mojarra 2.3.x via JoinFaces 4.7.12 | BootsFaces 1.5.0 | Spring DI | 9192 |
| jsf-butterfaces-reduced-scope | 2.7.18 | MyFaces via JoinFaces 4.7.12 | ButterFaces 3.5.0 | Spring DI | 9193 |
| jsf-icefaces-reduced-scope | 2.7.18 | Mojarra 2.3.x via JoinFaces 4.7.12 | ICEfaces ACE 4.3.0 | Spring DI | 9194 |

## Domain Model

### Core Entities

1. **Task** - Primary domain entity representing tasks, events, and notes
   - Fields: id, title, description, priority (P1/P2/P3), status (OPEN/IN_PROGRESS/BLOCKED/DONE/MIGRATED), entryType (TASK/EVENT/NOTE), horizon (DAILY/WEEKLY/MONTHLY/FUTURE), targetDate, completedDate, assignee, tags, taskList
   - Supports both traditional todo and BuJo rapid logging

2. **TaskList** - Collection/container for tasks
   - Fields: id, name, description, icon, themeColor, isShared, isArchived, sortOrder
   - One-to-many relationship with Task

3. **Tag** - Labels for categorizing tasks
   - Fields: id, name, color
   - Many-to-many relationship with Task

4. **ActivityLog** - Audit trail for task changes
   - Fields: id, action, details, task, performedBy, createdAt

### Enums

- **Priority**: P1_HIGH (danger), P2_MEDIUM (warning), P3_LOW (info)
- **Status**: OPEN (secondary), IN_PROGRESS (primary), BLOCKED (danger), DONE (success), MIGRATED (info)
- **EntryType**: TASK (•), EVENT (○), NOTE (—) - BuJo symbols
- **Horizon**: DAILY, WEEKLY, MONTHLY, FUTURE - BuJo time horizons

## Application Features

### A. Traditional Todo & Project Management
- **Today's Dashboard**: Tasks due today grouped by priority/assignee with quick-add and tomorrow preview
- **Lists & Collections Management**: Create, edit, color-code, share, and archive lists
- **Kanban Board View**: Group tasks by status with priority badges, progress indicators, assignees
- **Filters & Tag View**: Smart filters (High Priority Bugs, Due This Week, Assigned to Me) and tag filtering
- **Task Detail & Editor**: Full-page/modal editor for rich text, due dates, priority, assignee, tags, activity history

### B. Bullet Journal (BuJo) Workflow
- **Daily Log (Rapid Logging)**: Today's tasks, events, notes using BuJo notation with "Close Day" trigger
- **Intentional Migration (Promote/Demote)**:
  - Close Day: Review unfinished tasks, migrate to next day, promote to Monthly Log, or discard
  - Demote: Pull tasks from Monthly Log down into Daily/Weekly Log
- **Monthly Log**: Vertical timeline with Promoted Focus summary, Critical Path items, Waiting Room

### C. Unified Data Layer
- Both Traditional views and BuJo views read/write to the same Task database
- Completing a task in Kanban marks it complete (×) in Daily Log
- Setting a task's date to today surfaces it in the Daily Log

## Technical Architecture

### Backend
- **Spring Boot** (versions per module)
- **Spring Data JPA / Hibernate** for persistence
- **H2 in-memory database** for development (PostgreSQL for production)
- **Jakarta EE / Java EE APIs** (version per Spring Boot generation)

### Controller / State Layer
- **JSF @Named @ViewScoped Managed Beans** handling UI state, filtering, migration actions
- CDI integration varies by module:
  - Weld CDI for Mojarra, BootsFaces, ICEfaces modules
  - Spring DI for MyFaces, ButterFaces modules
- Reduced-scope galleries use Spring DI (`@Component` + `@SessionScope`) uniformly, with an in-memory `GalleryBean` and no persistence layer.

### View Layer
- **JSF Facelets** (.xhtml) for all modules
- **JSP** support for Spring Boot 2.7.x modules (BootsFaces, ButterFaces, ICEfaces)
- Template-based layout with `template.xhtml` using `<ui:insert name="content">`
- Persistent TopNavBar and SideNavBar

### Styling
- **Tailwind CSS** matching Nexus Linear design system
- Light mode, #005EB8 primary blue
- Manrope headings, Inter body font
- Google Material Symbols icons
- Flat tonal elevation

**Detailed Design System Specification**: See [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md) for the complete Editorial Efficiency design system including color palette, typography scale, elevation principles, component specifications, and do's/don'ts.

### UI Libraries Per Module
- **PrimeFaces 14**: Comprehensive component suite (Mojarra, MyFaces modules)
- **BootsFaces**: Bootstrap-based JSF components (BootsFaces module; reduced-scope gallery is the runnable demonstration)
- **ButterFaces**: Bootstrap 5 based components (ButterFaces module; reduced-scope gallery is the runnable demonstration)
- **ICEfaces ACE**: Advanced AJAX components (ICEfaces module; reduced-scope gallery is the runnable demonstration)

The reduced-scope galleries intentionally demonstrate the native component API
rather than the full Orchestra feature set. The original vendor modules remain
in place but are not yet runnable full applications.

## Configuration

### Parent POM
- Dependency management for all Spring Boot versions (2.7.18, 3.4.3, 4.0.0)
- Common plugin configuration (compiler, surefire, failsafe, spring-boot-maven-plugin)
- Java 27 as baseline (supports all Spring Boot versions)
- Maven profiles for building individual modules or all modules

### Per-Module Configuration
- Module-specific Spring Boot version
- Module-specific JSF implementation and version
- Module-specific UI library dependencies
- Module-specific CDI provider
- Unique server port and context path
- Database configuration (H2 in-memory)
- JSF project stage: Development

## Build & Deployment

### Maven Wrapper
- Generated for consistent builds across environments
- Profiles for selective module building

### IDE Support
- Maven-only configuration (no IDE-specific files generated)
- Compatible with IntelliJ IDEA, Eclipse, VS Code

### Testing Strategy (Full Test Pyramid)
- **Unit Tests**: JUnit 5 + Mockito for service/repository layers
- **Integration Tests**: @SpringBootTest with Testcontainers (PostgreSQL)
- **UI Tests**: Selenium/Playwright for end-to-end testing

## Development Workflow

1. **Database & Entities**: PostgreSQL schema and JPA entities
2. **Base Shell**: template.xhtml with Tailwind CSS, fonts, TopNavBar, SideNavBar
3. **Core CRUD**: Today's Dashboard, Create/Manage Lists, Task Detail Editor
4. **Views**: Kanban Board, Filters & Tag View
5. **BuJo Engine**: Daily Log, Monthly Log, MigrationService (Promote/Demote/Close Day)

## Decision Records

See `docs/adr/` for Architecture Decision Records documenting key technical choices.

## Future Considerations

- PostgreSQL production configuration
- Docker/containerization for each module
- CI/CD pipeline configuration
- Performance benchmarking across JSF implementations
- Accessibility (WCAG) compliance verification