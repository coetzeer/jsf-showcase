# ADR 0002: Java 27 as Baseline for All Modules

## Status
Accepted

## Context
The showcase spans three Spring Boot generations with different minimum Java requirements:
- Spring Boot 2.7.x: Minimum Java 11
- Spring Boot 3.x: Minimum Java 17
- Spring Boot 4.x: Minimum Java 21

We need a single JDK version that works for all modules.

## Decision
Use Java 27 (released September 2026, GA) as the baseline JDK for all modules.

## Alternatives Considered

### Option 1: Java 17 (LTS)
- Pros: Long-term support, wide ecosystem support
- Cons: Spring Boot 4.x requires Java 21+, so Spring Boot 4.0.0 module would not work

### Option 2: Java 21 (LTS)
- Pros: LTS, supports Spring Boot 2.7, 3.x, and 4.x
- Cons: Not the latest available; Java 27 offers newer language features and performance improvements

### Option 3: Java 27 (Selected)
- Pros: Latest GA release (Sept 2026), supports all Spring Boot versions, modern language features (pattern matching, records, virtual threads, etc.), best performance
- Cons: Not an LTS release (but GA and production-ready)

### Option 4: Per-Module JDK (Toolchain)
- Use Maven toolchains to compile each module with different JDK
- Pros: Each module uses its "native" minimum JDK
- Cons: Complex CI/CD setup, requires multiple JDKs installed, harder to develop locally

## Consequences

### Positive
- Single JDK for development and CI
- All modules compile and run on same runtime
- Access to latest Java language features (pattern matching for switch, record patterns, virtual threads)
- Spring Boot 4.0.0 fully supported
- Future-proof for Spring Boot 3.x and 4.x upgrades

### Negative
- Java 27 is not LTS (next LTS is Java 29 in 2027)
- Some enterprise environments may not yet support Java 27
- Potential for using preview APIs that could change

### Mitigation
- Avoid preview APIs (`--enable-preview` not used)
- Document Java 27 requirement clearly
- CI/CD can use Eclipse Temurin or Oracle OpenJDK 27 builds

## Implementation

Parent POM (`pom.xml`):
```xml
<properties>
    <maven.compiler.source>27</maven.compiler.source>
    <maven.compiler.target>27</maven.compiler.target>
    <java.version>27</java.version>
</properties>

<build>
    <pluginManagement>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
                <configuration>
                    <source>${maven.compiler.source}</source>
                    <target>${maven.compiler.target}</target>
                    <release>${java.version}</release>
                    <parameters>true</parameters>
                </configuration>
            </plugin>
        </plugins>
    </pluginManagement>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-enforcer-plugin</artifactId>
            <version>3.4.1</version>
            <executions>
                <execution>
                    <id>enforce-java</id>
                    <goals>
                        <goal>enforce</goal>
                    </goals>
                    <configuration>
                        <rules>
                            <requireJavaVersion>
                                <version>[27,)</version>
                            </requireJavaVersion>
                        </rules>
                    </configuration>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

## References
- [JDK 27 Release Notes](https://openjdk.org/projects/jdk/27/)
- [Spring Boot 4.0 System Requirements](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Release-Notes)
- [Oracle Java SE Support Roadmap](https://www.oracle.com/java/technologies/java-se-support-roadmap.html)