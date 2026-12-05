# ADR 0001: Multi-Module Maven Architecture for JSF Showcase

## Status
Accepted

## Context
We need to create a showcase demonstrating 5 different combinations of JSF implementations, UI libraries, and CDI providers with Spring Boot. Each combination should implement the same "Orchestra" todo application to enable direct comparison.

## Decision
Use a multi-module Maven project with a parent POM containing 5 child modules, one for each JSF stack combination.

## Alternatives Considered

### Option 1: Separate Independent Projects
- 5 completely separate Maven projects
- Pros: Complete isolation, independent versioning, no dependency conflicts
- Cons: Code duplication, harder to maintain consistency, no shared configuration, difficult to build/test all at once

### Option 2: Multi-Module with Shared Library
- Common JAR module with shared domain logic
- UI modules depend on common module
- Pros: Maximum code reuse, single source of truth for domain
- Cons: Couples modules together, version conflicts between Spring Boot generations, complex dependency management

### Option 3: Multi-Module with No Sharing (Selected)
- Parent POM with dependency management and plugin configuration
- Each module completely independent with its own dependencies
- Pros: 
  - Each module can use different Spring Boot/JSF versions without conflicts
  - Shared build configuration (compiler, test plugins, enforcer)
  - Can build all modules with one command or individually via profiles
  - Clear separation matches the showcase purpose (demonstrating differences)
  - No version conflict risk between Spring Boot 2.x, 3.x, 4.x
- Cons: Some code duplication in entity/bean definitions

## Consequences

### Positive
- Clean version isolation per module (Spring Boot 2.7, 3.4, 4.0)
- Each module demonstrates authentic configuration for its stack
- Easy to add/remove modules without affecting others
- Maven profiles enable selective building
- Parent POM enforces Java 27 baseline and common tooling

### Negative
- Entity classes and managed beans duplicated across modules
- Repository interfaces duplicated
- Facelets templates duplicated
- More total code to maintain

### Mitigation
- Use code generation or templating for boilerplate if duplication becomes problematic
- Document the intentional duplication in README
- Consider extracting only pure domain enums (Priority, Status, etc.) if they stabilize

## Implementation Notes

Parent POM (`pom.xml`) contains:
- `dependencyManagement` with all 3 Spring Boot BOMs
- `pluginManagement` for compiler, surefire, failsafe, spring-boot-maven-plugin
- `maven-enforcer-plugin` requiring Java 27
- Module list and build profiles for each module

Each module has:
- Own `pom.xml` with parent reference
- Module-specific Spring Boot version property
- Module-specific JSF/UI/CDI dependencies
- Unique `server.port` and `server.servlet.context-path`
- Module-specific `application.properties`