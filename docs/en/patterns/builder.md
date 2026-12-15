# Builder

**English** · [Español](../../es/patrones/builder.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Creational |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@BuilderPattern` |

## Intent

> Separate the construction of a complex object from its representation so that the same construction process can create different representations.
>
> — GoF, pg 97

## In a nutshell

A builder assembles a complex object step by step; a director knows the *order* of the steps, so the same construction process can produce different representations or configurations.

## When to use it

- The algorithm that creates the object must be independent of its parts and how they are assembled.
- The construction must allow different representations of the object.
- A constructor would need many (optional) parameters or the object must be validated before it is used.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@BuilderPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@BuilderPattern.Director` | Builds the product by calling the builder steps in a given order (e.g. quickMatch(), rankedMatch()). | classes, interfaces and enums | – |
| `@BuilderPattern.Builder` | Interface (or abstract class) that declares the construction steps. | classes, interfaces and enums | – |
| `@BuilderPattern.ConcreteBuilder` | Implements the steps, keeps the partial product and returns the result (build()/getResult()). | classes, interfaces and enums | – |
| `@BuilderPattern.Product` | The complex object under construction. | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@BuilderPattern` itself

Use `@BuilderPattern` on a type for the common *fluent builder* idiom (a static nested `Builder` class without director) when you do not want to annotate every role.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class MatchDirector {
    <<@Director>>
    +quickMatch(host) Match
    +rankedMatch(host) Match
  }
  class MatchBuilder {
    <<@Builder>>
    +reset() MatchBuilder
    +maxPlayers(n) MatchBuilder
    +addPlayer(name) MatchBuilder
    +build() Match
  }
  class StandardMatchBuilder { <<@ConcreteBuilder>> }
  class Match { <<@Product>> }
  MatchDirector o--> MatchBuilder
  MatchBuilder <|.. StandardMatchBuilder
  StandardMatchBuilder ..> Match : builds
```

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`BuilderExampleTest.java`](../../../src/test/java/org/jpatterns/examples/builder/BuilderExampleTest.java).

```java
package org.jpatterns.examples.builder;

import org.jpatterns.gof.BuilderPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@BuilderPattern.Product(comment = "Complex object with many optional parts")
class Match {
  final List<String> players = new ArrayList<String>();
  int maxPlayers;
  int turnSeconds;
  boolean ranked;
}

@BuilderPattern.Builder(participants = {Match.class, MatchDirector.class})
interface MatchBuilder {
  MatchBuilder reset();
  MatchBuilder maxPlayers(int n);
  MatchBuilder turnSeconds(int s);
  MatchBuilder ranked(boolean ranked);
  MatchBuilder addPlayer(String name);
  Match build();
}

@BuilderPattern.ConcreteBuilder
class StandardMatchBuilder implements MatchBuilder {
  private Match match = new Match();

  public MatchBuilder reset() { match = new Match(); return this; }
  public MatchBuilder maxPlayers(int n) { match.maxPlayers = n; return this; }
  public MatchBuilder turnSeconds(int s) { match.turnSeconds = s; return this; }
  public MatchBuilder ranked(boolean r) { match.ranked = r; return this; }

  public MatchBuilder addPlayer(String name) {
    if (match.players.size() == match.maxPlayers) {
      throw new IllegalStateException("Match is full");
    }
    match.players.add(name);
    return this;
  }

  public Match build() {
    Match result = match;
    reset();
    return result;
  }
}

@BuilderPattern.Director(comment = "Knows the construction steps of each kind of match")
class MatchDirector {
  private final MatchBuilder builder;

  MatchDirector(MatchBuilder builder) { this.builder = builder; }

  Match quickMatch(String host) {
    return builder.reset().maxPlayers(2).turnSeconds(30).ranked(false)
        .addPlayer(host).build();
  }

  Match rankedMatch(String host) {
    return builder.reset().maxPlayers(4).turnSeconds(90).ranked(true)
        .addPlayer(host).build();
  }
}

public class BuilderExampleTest {
  @Test
  public void directorBuildsDifferentRepresentationsWithTheSameSteps() {
    MatchDirector director = new MatchDirector(new StandardMatchBuilder());
    Match quick = director.quickMatch("ana");
    Match ranked = director.rankedMatch("luis");
    assertEquals(2, quick.maxPlayers);
    assertTrue(ranked.ranked);
    assertEquals("luis", ranked.players.get(0));
  }
}
```

## In Java and Spring

- JDK: `StringBuilder`, `Stream.builder()`, `java.net.http.HttpRequest.newBuilder()` (Java 11+), `Locale.Builder`.
- Spring: `ResponseEntity.status(...).header(...).body(...)`, `UriComponentsBuilder`, `MockMvcRequestBuilders` in tests.
- Lombok's `@Builder` generates a fluent builder (without director).

## Common mistakes

- Calling any class with setters a "builder": the point is to separate the construction process from the product.
- Forgetting to reset the builder after `build()`, so two products share state.
- Annotating Lombok-generated builders: the generated class does not exist in your source code, annotate the product with `@BuilderPattern.Product` and explain it in `comment`.

## Related patterns

- [Abstract Factory](abstract-factory.md) (`@AbstractFactoryPattern`)
- [Composite](composite.md) (`@CompositePattern`)

## See also

- Source code and Javadoc of the annotations: [`BuilderPattern.java`](../../../src/main/java/org/jpatterns/gof/BuilderPattern.java)
- Original JPatterns tests using this pattern: [`BuilderTest.java`](../../../src/test/java/org/jpatterns/gof/BuilderTest.java)
- [Quick reference](../quick-reference.md#builderpattern)

---

← Previous: [Abstract Factory](abstract-factory.md) · Next: [Factory Method](factory-method.md) →
