# ADR 0003: CDI Provider Selection Per Module

## Status
Accepted

## Context
Each JSF implementation has a natural CDI integration:
- Mojarra (Jakarta Faces) → Weld (reference implementation)
- MyFaces → Can use either Weld or Spring DI
- Spring Boot provides Spring DI out of the box

We need to choose CDI providers that represent real-world usage patterns for each stack.

## Decision
Assign CDI providers based on the most common/idiomatic pairing for each JSF implementation:

| Module | JSF Implementation | CDI Provider | Rationale |
|--------|-------------------|--------------|-----------|
| jsf-mojarra | Mojarra 4.1.1 | Weld 5.1.2 | Reference implementation pairing; Jakarta EE standard |
| jsf-myfaces | MyFaces (JoinFaces 5.4.2) | Spring DI | JoinFaces integrates MyFaces with Spring DI natively |
| jsf-bootsfaces | Mojarra 2.3.x (JoinFaces 4.7.12) | Weld 3.1.9 | Mojarra + Weld is standard; JoinFaces 4.x supports Weld |
| jsf-butterfaces | MyFaces (JoinFaces 4.7.12) | Spring DI | JoinFaces 4.x default for MyFaces is Spring DI |
| jsf-icefaces | Mojarra 2.3.19 | Weld 3.1.9 | ICEfaces historically pairs with Weld/CDI |

## Alternatives Considered

### Option 1: Uniform CDI (All Weld)
- Pros: Consistency, single CDI implementation to understand
- Cons: Not representative of real-world Spring Boot + JSF usage; Spring DI is more common in Spring Boot apps

### Option 2: Uniform CDI (All Spring DI)
- Pros: Pure Spring ecosystem, simpler mental model
- Cons: Mojarra 4.x and ICEfaces work better with Weld; not idiomatic for those stacks

### Option 3: Per-Module Idiomatic Choice (Selected)
- Pros: Each module demonstrates the most natural/recommended CDI integration for its stack; showcases both Weld and Spring DI patterns
- Cons: Two different CDI programming models to maintain; beans annotated differently (@Named vs @Component, @ViewScoped vs custom scope)

## Consequences

### Positive
- Authentic representation of each stack's recommended configuration
- Demonstrates both CDI approaches (Jakarta CDI/Weld and Spring DI)
- JoinFaces modules use framework defaults (less configuration)
- Weld modules show Jakarta EE standard CDI usage

### Negative
- Managed beans use different annotations per module:
  - Weld modules: `@Named` + `@ViewScoped` (jakarta.faces.view.ViewScoped)
  - Spring DI modules: `@Component` + custom view scope or `@Scope("view")`
- Different bean lifecycle management
- Different injection mechanisms (`@Inject` vs `@Autowired`)

### Mitigation
- Document the annotation differences in each module's README
- Use consistent naming patterns for beans despite different annotations
- Consider creating a base abstract bean class per CDI style

## Implementation Details

### Weld CDI Modules (jsf-mojarra, jsf-bootsfaces, jsf-icefaces)
```java
@Named
@ViewScoped
public class TaskBean implements Serializable {
    @Inject
    private TaskService taskService;
    // ...
}
```
Dependencies:
- `org.jboss.weld.servlet:weld-servlet-shaded`
- `jakarta.faces:jakarta.faces-api` or `jakarta.faces:jakarta.faces`

### Spring DI Modules (jsf-myfaces, jsf-butterfaces)
```java
@Component
@Scope("view")  // Requires custom view scope registration
public class TaskBean implements Serializable {
    @Autowired
    private TaskService taskService;
    // ...
}
```
Or with JoinFaces:
```java
@Named  // JoinFaces bridges @Named to Spring
@ViewScoped  // JoinFaces provides this
public class TaskBean implements Serializable {
    @Autowired
    private TaskService taskService;
    // ...
}
```
Dependencies:
- JoinFaces provides Spring DI integration automatically
- No explicit Weld dependency

## JoinFaces CDI Behavior

JoinFaces 4.x (Spring Boot 2.7):
- Default CDI: Spring DI
- `@Named` works via Spring's JSR-330 support
- `@ViewScoped` provided by JoinFaces

JoinFaces 5.x (Spring Boot 3.x):
- Default CDI: Spring DI
- Better Jakarta EE 10 alignment
- `@Named` and `@ViewScoped` work seamlessly

## References
- [Weld Documentation](https://weld.cdi.spec.org/)
- [JoinFaces Reference Guide](https://joinfaces.org/documentation/)
- [Spring Boot JSF Integration](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/#web.servlet.jsf)
- [Jakarta CDI Specification](https://jakarta.ee/specifications/cdi/)