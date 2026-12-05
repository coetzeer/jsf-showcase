# ADR 0004: H2 In-Memory Database for Development

## Status
Accepted

## Context
The showcase needs a database for the todo application persistence. Each module should be self-contained and runnable without external dependencies for easy demonstration and testing.

## Decision
Use H2 in-memory database for all modules during development and testing. Configure for PostgreSQL compatibility mode for production deployment.

## Alternatives Considered

### Option 1: PostgreSQL (via Testcontainers)
- Pros: Production parity, exact same SQL dialect, tests catch PG-specific issues
- Cons: Requires Docker, slower startup, heavier CI requirements, not zero-config for local dev

### Option 2: H2 In-Memory (Selected)
- Pros: Zero-config, instant startup, embedded in JVM, no external dependencies, perfect for demos
- Cons: Not production-ready, some SQL dialect differences from PostgreSQL

### Option 3: H2 File-Based
- Pros: Persists across restarts, still zero-config
- Cons: File locking issues in multi-module runs, cleanup needed

### Option 4: Per-Module Choice
- Pros: Each module can showcase different database configurations
- Cons: Inconsistent developer experience, more configuration to maintain

## Consequences

### Positive
- All modules run with `mvn spring-boot:run` immediately
- No Docker/Testcontainers needed for basic development
- Fast test execution (in-memory)
- Easy to reset state (restart app)
- Consistent across all 5 modules

### Negative
- Not suitable for production
- H2 PostgreSQL compatibility mode not 100% perfect
- Some PostgreSQL-specific features unavailable (JSONB, advanced indexing, etc.)
- Testcontainers still needed for integration tests to verify PostgreSQL compatibility

### Mitigation
- Use H2 PostgreSQL compatibility mode: `MODE=PostgreSQL`
- Configure Hibernate dialect as `H2Dialect` (not PostgreSQLDialect)
- Integration tests use Testcontainers with real PostgreSQL
- Document production deployment requires PostgreSQL configuration changes

## Implementation

### application.properties (all modules)
```properties
# H2 In-Memory with PostgreSQL compatibility
spring.datasource.url=jdbc:h2:mem:jsfshowcase;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;MODE=PostgreSQL
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA/Hibernate
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### H2 Console (optional, for debugging)
```properties
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
spring.h2.console.settings.web-allow-others=false
```

### Test Configuration (Integration Tests)
```java
@Testcontainers
@SpringBootTest
class TaskRepositoryIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("jsfshowcase")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
    }
    // ...
}
```

## Production Configuration (Reference)

For production deployment, each module would use:
```properties
# PostgreSQL Production
spring.datasource.url=jdbc:postgresql://localhost:5432/jsfshowcase
spring.datasource.driver-class-name=org.postgresql.Driver
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false

# Connection Pool (HikariCP - Spring Boot default)
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
```

## References
- [H2 Database Documentation](https://h2database.com/html/main.html)
- [Spring Boot H2 Configuration](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/#data.sql.h2)
- [Testcontainers PostgreSQL Module](https://www.testcontainers.org/modules/databases/postgres/)
- [Hibernate Dialects](https://docs.jboss.org/hibernate/orm/6.2/javadocs/org/hibernate/dialect/package-summary.html)