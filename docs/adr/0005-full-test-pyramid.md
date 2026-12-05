# ADR 0005: Full Test Pyramid Strategy

## Status
Accepted

## Context
The showcase should demonstrate production-quality testing practices across all modules. Each module implements the same application, so testing approach should be consistent.

## Decision
Implement a full test pyramid for each module:
1. **Unit Tests** (70%) - JUnit 5 + Mockito, fast, isolated
2. **Integration Tests** (20%) - @SpringBootTest with Testcontainers (PostgreSQL)
3. **UI/End-to-End Tests** (10%) - Playwright for browser automation

## Alternatives Considered

### Option 1: Unit Tests Only
- Pros: Fast, simple, no external dependencies
- Cons: Doesn't verify Spring context, JPA queries, JSF view rendering, or real user flows

### Option 2: Unit + Integration Tests
- Pros: Good coverage of backend, verifies Spring/JPA wiring
- Cons: Misses UI layer bugs, JSF component behavior, browser-specific issues

### Option 3: Full Test Pyramid (Selected)
- Pros: Comprehensive coverage, catches bugs at appropriate levels, fast feedback (unit) to high confidence (e2e)
- Cons: More complex setup, slower CI, requires Playwright/Testcontainers infrastructure

## Consequences

### Positive
- High confidence in correctness across all layers
- Unit tests provide fast feedback during development
- Integration tests verify Spring Data JPA, JSF configuration, security
- UI tests verify actual user workflows and component interactions
- Each module can be tested independently

### Negative
- Significant test code to maintain across 5 modules
- UI tests are flaky and slow
- Testcontainers requires Docker in CI
- Playwright requires browser binaries

### Mitigation
- Share test utilities and base classes where possible
- Use test profiles to run unit tests by default, integration/ui on demand
- Parallelize test execution in CI
- Use Playwright's auto-waiting and retry mechanisms

## Implementation

### Unit Tests (src/test/java)
```java
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void shouldCreateTaskWithDefaults() {
        // Given
        Task task = new Task("Test Task");
        
        // When
        Task saved = taskService.save(task);
        
        // Then
        assertThat(saved.getStatus()).isEqualTo(Status.OPEN);
        assertThat(saved.getPriority()).isEqualTo(Priority.P3_LOW);
        verify(taskRepository).save(task);
    }
}
```

### Integration Tests (src/test/java)
```java
@Testcontainers
@SpringBootTest
@Transactional
class TaskRepositoryIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TaskRepository taskRepository;

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
    }

    @Test
    void shouldFindOverdueTasks() {
        // Given
        Task overdue = new Task("Overdue");
        overdue.setTargetDate(LocalDate.now().minusDays(1));
        overdue.setStatus(Status.OPEN);
        taskRepository.save(overdue);

        // When
        List<Task> overdueTasks = taskRepository.findOverdueTasks(LocalDate.now(), Status.DONE);

        // Then
        assertThat(overdueTasks).hasSize(1);
        assertThat(overdueTasks.get(0).getTitle()).isEqualTo("Overdue");
    }
}
```

### UI Tests (src/test/java or separate e2e folder)
```java
@PlaywrightTest
class TodoApplicationUITest {

    @Test
    void shouldCreateAndCompleteTask(Page page) {
        page.navigate("http://localhost:9090/jsf-mojarra/");
        
        // Navigate to Today's Dashboard
        page.click("text=Today's Dashboard");
        
        // Add new task
        page.fill("input[placeholder='Add a task...']", "Test task from Playwright");
        page.click("button:has-text('Add')");
        
        // Verify task appears
        expect(page.locator("text=Test task from Playwright")).toBeVisible();
        
        // Complete task
        page.click("button:has-text('Complete')");
        
        // Verify completed
        expect(page.locator("text=Test task from Playwright")).toHaveClass(/completed/);
    }
}
```

### Test Dependencies (parent pom.xml)
```xml
<dependencyManagement>
    <dependencies>
        <!-- JUnit 5 -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
        
        <!-- Mockito -->
        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-core</artifactId>
            <version>${mockito.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-junit-jupiter</artifactId>
            <version>${mockito.version}</version>
            <scope>test</scope>
        </dependency>
        
        <!-- Testcontainers -->
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>testcontainers</artifactId>
            <version>${testcontainers.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>${testcontainers.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>postgresql</artifactId>
            <version>${testcontainers.version}</version>
            <scope>test</scope>
        </dependency>
        
        <!-- Playwright (optional, for UI tests) -->
        <dependency>
            <groupId>com.microsoft.playwright</groupId>
            <artifactId>playwright-junit5</artifactId>
            <version>1.44.0</version>
            <scope>test</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### Maven Surefire/Failsafe Configuration
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.2.5</version>
    <configuration>
        <includes>
            <include>**/*Test.java</include>
            <include>**/*Tests.java</include>
        </includes>
        <excludedGroups>integration,ui</excludedGroups>
    </configuration>
</plugin>
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-failsafe-plugin</artifactId>
    <version>3.2.5</version>
    <configuration>
        <includes>
            <include>**/*IntegrationTest.java</include>
            <include>**/*IT.java</include>
            <include>**/*UITest.java</include>
        </includes>
        <groups>integration,ui</groups>
    </configuration>
    <executions>
        <execution>
            <goals>
                <goal>integration-test</goal>
                <goal>verify</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

### Test Profiles
```xml
<profiles>
    <profile>
        <id>unit-tests</id>
        <activation>
            <activeByDefault>true</activeByDefault>
        </activation>
        <build>
            <plugins>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-surefire-plugin</artifactId>
                </plugin>
            </plugins>
        </build>
    </profile>
    <profile>
        <id>integration-tests</id>
        <build>
            <plugins>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-failsafe-plugin</artifactId>
                </plugin>
            </plugins>
        </build>
    </profile>
    <profile>
        <id>ui-tests</id>
        <build>
            <plugins>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-failsafe-plugin</artifactId>
                </plugin>
            </plugins>
        </build>
    </profile>
    <profile>
        <id>all-tests</id>
        <build>
            <plugins>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-surefire-plugin</artifactId>
                </plugin>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-failsafe-plugin</artifactId>
                </plugin>
            </plugins>
        </build>
    </profile>
</profiles>
```

## CI/CD Pipeline Stages
1. **Unit Tests** - Run on every commit (fast, ~30 seconds)
2. **Integration Tests** - Run on PR merge to main (requires Docker, ~2-3 minutes)
3. **UI Tests** - Run nightly or on release tags (slowest, ~5-10 minutes)

## References
- [Test Pyramid - Martin Fowler](https://martinfowler.com/bliki/TestPyramid.html)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://site.mockito.org/)
- [Testcontainers](https://www.testcontainers.org/)
- [Playwright Java](https://playwright.dev/java/)
- [Spring Boot Testing](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/#testing)