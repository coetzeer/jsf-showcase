# JSF Showcase - Orchestra Todo Application

A multi-module Maven project demonstrating different JSF/Spring Boot stack combinations. The two PrimeFaces modules (`jsf-mojarra`, `jsf-myfaces`) implement the full "Orchestra" todo application - a hybrid task management and Bullet Journal (BuJo) productivity app. The BootsFaces, ButterFaces and ICEfaces modules add reduced-scope native component galleries for those vendor libraries.

## Quick Start

### Prerequisites
- Java 27 (JDK 27 GA, September 2026)
- Maven 3.9+ (or use included Maven Wrapper)

### Build All Modules
```bash
./mvnw clean install -Pall-modules
```

### Build Individual Module
```bash
./mvnw clean install -pl jsf-mojarra -am
./mvnw clean install -pl jsf-myfaces -am
./mvnw clean install -pl jsf-bootsfaces -am
./mvnw clean install -pl jsf-butterfaces -am
./mvnw clean install -pl jsf-icefaces -am

# Reduced-scope native component galleries
./mvnw clean install -pl jsf-bootsfaces-reduced-scope -am
./mvnw clean install -pl jsf-butterfaces-reduced-scope -am
./mvnw clean install -pl jsf-icefaces-reduced-scope -am
```

### Run a Module
```bash
# Mojarra + PrimeFaces (port 9090)
./mvnw spring-boot:run -pl jsf-mojarra

# MyFaces + PrimeFaces (port 9091)
./mvnw spring-boot:run -pl jsf-myfaces

# BootsFaces (port 9092)
./mvnw spring-boot:run -pl jsf-bootsfaces

# ButterFaces (port 9093)
./mvnw spring-boot:run -pl jsf-butterfaces

# ICEfaces (port 9094)
./mvnw spring-boot:run -pl jsf-icefaces

# Reduced-scope native component galleries (ports 9192-9194)
./mvnw spring-boot:run -pl jsf-bootsfaces-reduced-scope
./mvnw spring-boot:run -pl jsf-butterfaces-reduced-scope
./mvnw spring-boot:run -pl jsf-icefaces-reduced-scope
```

Then open `http://localhost:<port>/<context-path>/` in your browser.

> **Scope note:** `jsf-mojarra` and `jsf-myfaces` implement the full Orchestra
> application. The `*-reduced-scope` modules are native component galleries, not
> full applications. The original `jsf-bootsfaces`, `jsf-butterfaces` and
> `jsf-icefaces` modules still contain copied PrimeFaces views and are not yet
> runnable full applications; see
> [ADR 0006](docs/adr/0006-reduced-scope-gallery-modules.md).

## Module Overview

| Module | Spring Boot | JSF Impl | UI Library | CDI | Port | Context Path |
|--------|-------------|----------|------------|-----|------|--------------|
| jsf-mojarra | 4.0.0 | Mojarra 4.1.1 | PrimeFaces 14 | Weld 5.1.2 | 9090 | /jsf-mojarra |
| jsf-myfaces | 3.4.3 | MyFaces (JF 5.4.2) | PrimeFaces 14 | Spring DI | 9091 | /jsf-myfaces |
| jsf-bootsfaces | 2.7.18 | Mojarra (JF 4.7.12) | BootsFaces | Weld 3.1.9 | 9092 | /jsf-bootsfaces |
| jsf-butterfaces | 2.7.18 | MyFaces (JF 4.7.12) | ButterFaces | Spring DI | 9093 | /jsf-butterfaces |
| jsf-icefaces | 2.7.18 | Mojarra 2.3.19 | ICEfaces ACE | Weld 3.1.9 | 9094 | /jsf-icefaces |
| jsf-bootsfaces-reduced-scope | 2.7.18 | Mojarra (JF 4.7.12) | BootsFaces | Spring DI | 9192 | /jsf-bootsfaces-reduced-scope |
| jsf-butterfaces-reduced-scope | 2.7.18 | MyFaces (JF 4.7.12) | ButterFaces | Spring DI | 9193 | /jsf-butterfaces-reduced-scope |
| jsf-icefaces-reduced-scope | 2.7.18 | Mojarra (JF 4.7.12) | ICEfaces ACE | Spring DI | 9194 | /jsf-icefaces-reduced-scope |

## Application Features

### Traditional Todo Management
- Today's Dashboard with priority grouping
- Lists/Collections management (create, edit, color-code, archive)
- Kanban Board (TO DO → IN PROGRESS → BLOCKED → DONE)
- Smart Filters & Tag-based filtering
- Rich Task Editor (due dates, priority, assignee, tags, activity log)

### Bullet Journal (BuJo) Workflow
- Daily Log with Rapid Logging (• tasks, ○ events, — notes)
- Close Day review with migration (promote/demote/discard)
- Monthly Log with timeline and promoted focus
- Unified data layer - same tasks in both views

## Architecture

```
jsf-showcase/
├── pom.xml                          # Parent POM
├── GLOSSARY.md                      # Domain terminology
├── docs/
│   ├── DESIGN.md                    # Design document
│   └── adr/                         # Architecture Decision Records
│       ├── 0001-multi-module-maven-architecture.md
│       ├── 0002-java-27-baseline.md
│       ├── 0003-cdi-provider-selection.md
│       ├── 0004-h2-in-memory-database.md
│       ├── 0005-full-test-pyramid.md
│       └── 0006-reduced-scope-gallery-modules.md
├── jsf-mojarra/
├── jsf-myfaces/
├── jsf-bootsfaces/
├── jsf-butterfaces/
├── jsf-icefaces/
├── jsf-bootsfaces-reduced-scope/
├── jsf-butterfaces-reduced-scope/
└── jsf-icefaces-reduced-scope/
```

Each module contains:
- Spring Boot application class
- JPA Entities (Task, TaskList, Tag, ActivityLog)
- Enums (Priority, Status, EntryType, Horizon)
- Spring Data JPA Repositories
- JSF Configuration (faces-config.xml, web.xml)
- Application properties
- Facelets templates and views (to be implemented)

## Technology Stack

### Core
- **Java 27** - Baseline for all modules
- **Spring Boot** - 2.7.18 / 3.4.3 / 4.0.0 per module
- **Spring Data JPA** - Hibernate ORM
- **H2 Database** - In-memory for development

### JSF Implementations
- **Mojarra 4.1.1** - Jakarta Faces 4.0 (jsf-mojarra)
- **Mojarra 2.3.x** - Via JoinFaces 4.7.12 (jsf-bootsfaces)
- **Mojarra 2.3.19** - Direct dependency (jsf-icefaces)
- **MyFaces** - Via JoinFaces 5.4.2 (jsf-myfaces) and 4.7.12 (jsf-butterfaces)

### UI Component Libraries
- **PrimeFaces 14** - Comprehensive component suite
- **BootsFaces 1.5** - Bootstrap-based components
- **ButterFaces 3.5** - Bootstrap 5 components
- **ICEfaces ACE 4.3** - AJAX push components

The three vendor libraries are demonstrated by the `*-reduced-scope` gallery
modules. Those galleries compile to Java 21 bytecode because Spring Boot 2.7
cannot read Java 27 class files at runtime; they still run on the Java 27 JDK.

### CDI Providers
- **Weld 5.1.2** - Jakarta CDI reference (Mojarra, ICEfaces)
- **Weld 3.1.9** - For Spring Boot 2.7 modules (BootsFaces)
- **Spring DI** - Native Spring injection (MyFaces, ButterFaces via JoinFaces)

### Testing
- JUnit 5 + Mockito (unit)
- Testcontainers + PostgreSQL (integration)
- Playwright (UI/e2e)

## Development

### Project Structure Per Module
```
jsf-<module>/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/jsf/showcase/<module>/
│   │   │   ├── <Module>Application.java
│   │   │   ├── entity/
│   │   │   └── repository/
│   │   ├── resources/
│   │   │   └── application.properties
│   │   └── webapp/
│   │       └── WEB-INF/
│   │           ├── faces-config.xml
│   │           └── web.xml
│   └── test/
│       └── java/...
```

### Running Tests
```bash
# Unit tests only (default)
./mvnw test

# Integration tests (requires Docker)
./mvnw verify -Pintegration-tests

# All tests including UI
./mvnw verify -Pall-tests
```

## Documentation

- [Design Document](docs/DESIGN.md) - Overall architecture and features
- [Design System Specification](docs/DESIGN_SYSTEM.md) - Editorial Efficiency design system (colors, typography, components)
- [Glossary](GLOSSARY.md) - Domain terminology
- [ADRs](docs/adr/) - Architecture Decision Records

## License

MIT License - See LICENSE file for details.