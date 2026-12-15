# Installation

**English** · [Español](../es/instalacion.md) · [Index](README.md) · [User guide](user-guide.md)

JPatterns is a small jar with **no dependencies**. Its bytecode targets Java 8, so it works with any project on
Java 8 or later (including Spring Boot 3 on Java 17/21). There are three ways to add it to your project.

## Option A: JitPack (recommended)

[JitPack](https://jitpack.io) builds the library directly from this GitHub repository, so you do not need to
install anything.

### Maven (`pom.xml`)

Add the JitPack repository (inside `<project>`) and the dependency (inside `<dependencies>`):

```xml
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>
```

```xml
<dependency>
  <groupId>com.github.gii-is-DP1</groupId>
  <artifactId>jpatterns</artifactId>
  <version>v0.1.0</version>
</dependency>
```

### Gradle (`build.gradle`)

```groovy
repositories {
    mavenCentral()
    maven { url 'https://jitpack.io' }
}

dependencies {
    implementation 'com.github.gii-is-DP1:jpatterns:v0.1.0'
}
```

The version is the name of a release tag of this repository (`v0.1.0`). The first time somebody asks JitPack for a
version it builds it, so the first download can take a minute.

## Option B: build it and install it in your local Maven repository

```bash
git clone https://github.com/gii-is-DP1/jpatterns.git
cd jpatterns
mvn install
```

Then add the dependency without any extra repository:

```xml
<dependency>
  <groupId>org.jpatterns</groupId>
  <artifactId>jpatterns</artifactId>
  <version>0.1.0</version>
</dependency>
```

This works offline, but every member of the team (and the continuous integration server, if any) has to do it.

## Option C: the original release in Maven Central

The original JPatterns 0.0.1 was published in Maven Central in 2011. It is useful as a last resort, but it is
**older than this repository**: it lacks later additions such as `@MementoPattern.MementoImpl`, the extended Javadoc
and the metadata fixes of this fork (see [CHANGES.md](../../CHANGES.md)). Use it only if options A and B are not
possible:

```xml
<dependency>
  <groupId>org.jpatterns</groupId>
  <artifactId>jpatterns</artifactId>
  <version>0.0.1</version>
</dependency>
```

## Check that it works

Annotate any class and compile:

```java
import org.jpatterns.gof.FacadePattern;

@FacadePattern(comment = "Entry point to start a match")
public class MatchSetupFacade { }
```

`mvn compile` (or `./mvnw compile`) must finish without errors. In the IDE, hovering over `@FacadePattern` shows
its documentation; if it does not, ask the IDE to download the sources of the dependencies (in IntelliJ: Maven
tool window → *Download Sources and Documentation*; in VS Code / Eclipse it is usually automatic).

## Scope of the dependency

Leave the default scope (`compile` in Maven, `implementation` in Gradle). The annotations are retained at runtime
so that tools can read them, and the jar is tiny.
