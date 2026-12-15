# Installation

**English** · [Español](../es/instalacion.md) · [Index](README.md) · [User guide](user-guide.md)

Use the original JPatterns release, **`org.jpatterns:jpatterns:0.0.1`**, published in Maven Central. It is a small
jar with **no dependencies** and works in any Java project, including Spring Boot 3 on Java 17/21. Since it is in
Maven Central, you do not need to add any repository.

## Maven (`pom.xml`)

Add the dependency inside `<dependencies>`:

```xml
<dependency>
  <groupId>org.jpatterns</groupId>
  <artifactId>jpatterns</artifactId>
  <version>0.0.1</version>
</dependency>
```

## Gradle (`build.gradle`)

```groovy
dependencies {
    implementation 'org.jpatterns:jpatterns:0.0.1'
}
```

## Check that it works

Annotate any class and compile:

```java
import org.jpatterns.gof.FacadePattern;

@FacadePattern(comment = "Entry point to start a match")
public class MatchSetupFacade { }
```

`mvn compile` (or `./mvnw compile`) must finish without errors.

## Documentation in the IDE

Version 0.0.1 includes its original Javadoc, which is short (mainly the intent of each pattern). The IDE shows it
when you hover over an annotation; if it does not, ask the IDE to download the sources of the dependencies (in
IntelliJ: Maven tool window → *Download Sources and Documentation*; in VS Code / Eclipse it is usually automatic).
The complete documentation (roles, where each annotation can be placed, examples...) is on this site.

## Differences with the code of this repository

Everything documented on this site works with version 0.0.1 (all the examples compile and run against it), with
these exceptions:

- `@MementoPattern.MementoImpl` does not exist in 0.0.1. Annotate the implementation of the memento with
  `@MementoPattern.Memento` as well and explain it in `comment` (see [Memento](patterns/memento.md)).
- The `related` patterns of `@MementoPattern` and `@BusinessDelegatePattern`, and the links of `@CommandPattern`, are
  the original ones. This only matters if you read the `@DesignPattern` meta-annotation by reflection.

## Scope of the dependency

Leave the default scope (`compile` in Maven, `implementation` in Gradle). The annotations are retained at runtime
so that tools can read them, and the jar is tiny.
