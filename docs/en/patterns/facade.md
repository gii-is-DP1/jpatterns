# Facade

**English** · [Español](../../es/patrones/facade.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Structural |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@FacadePattern` |

## Intent

> Provide a unified interface to a set of interfaces in a subsystem. Facade defines a higher-level interface that makes the subsystem easier to use.
>
> — GoF, pg 185

## In a nutshell

A facade offers a simple, high-level entry point to a subsystem made of several classes. Clients use the facade; the subsystem classes do not know it exists.

## When to use it

- You want to provide a simple interface to a complex subsystem.
- You want to reduce the dependencies between clients and the classes of a subsystem.
- You want to layer your system: each layer is accessed through a facade.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@FacadePattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@FacadePattern` itself

Facade has **no role annotations**: put `@FacadePattern` on the facade class and list the subsystem classes in `participants`. Subsystem classes are not annotated.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class MatchSetupFacade {
    <<@FacadePattern>>
    +startMatch(game, host, guest) String
  }
  class PlayerRegistry
  class BoardFactory
  class MatchRepository
  MatchSetupFacade --> PlayerRegistry
  MatchSetupFacade --> BoardFactory
  MatchSetupFacade --> MatchRepository
```

Original structure diagram (GoF notation):

![FacadeStructure](../../../src/main/java/org/jpatterns/gof/doc-files/FacadeStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`FacadeExampleTest.java`](../../../src/test/java/org/jpatterns/examples/facade/FacadeExampleTest.java).

```java
package org.jpatterns.examples.facade;

import org.jpatterns.gof.FacadePattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

// Subsystem classes: they do NOT know the facade and need no annotation.
class PlayerRegistry {
  boolean exists(String player) { return !player.isEmpty(); }
}

class BoardFactory {
  String newBoard(String game) { return game + "-board"; }
}

class MatchRepository {
  final List<String> saved = new ArrayList<String>();
  void save(String match) { saved.add(match); }
}

@FacadePattern(
    participants = {PlayerRegistry.class, BoardFactory.class, MatchRepository.class},
    comment = "Single entry point to start a match; hides the order of the calls")
class MatchSetupFacade {
  private final PlayerRegistry players;
  private final BoardFactory boards;
  private final MatchRepository matches;

  MatchSetupFacade(PlayerRegistry p, BoardFactory b, MatchRepository m) {
    this.players = p;
    this.boards = b;
    this.matches = m;
  }

  String startMatch(String game, String host, String guest) {
    if (!players.exists(host) || !players.exists(guest)) {
      throw new IllegalArgumentException("Unknown player");
    }
    String match = host + " vs " + guest + " @ " + boards.newBoard(game);
    matches.save(match);
    return match;
  }
}

public class FacadeExampleTest {
  @Test
  public void clientsUseOnlyTheFacade() {
    MatchRepository repo = new MatchRepository();
    MatchSetupFacade facade = new MatchSetupFacade(new PlayerRegistry(), new BoardFactory(), repo);
    assertEquals("ana vs luis @ chess-board", facade.startMatch("chess", "ana", "luis"));
    assertEquals(1, repo.saved.size());
  }
}
```

## In Java and Spring

- SLF4J is literally the *Simple Logging Facade for Java*.
- `javax.faces.context.FacesContext` and `java.net.URL` hide several collaborating classes.
- Spring: a `@Service` that orchestrates several repositories and services to implement one use case acts as a facade for the controllers.

## Common mistakes

- Calling Facade a class that just forwards calls to ONE other class (that may be a Proxy, an Adapter or simply unnecessary).
- A facade that grows until it contains the business logic of the whole application (*god object*).
- Trying to use `@FacadePattern.Something`: there are no nested role annotations.

## Related patterns

- [Abstract Factory](abstract-factory.md) (`@AbstractFactoryPattern`)
- [Mediator](mediator.md) (`@MediatorPattern`)
- [Singleton](singleton.md) (`@SingletonPattern`)

## See also

- Source code and Javadoc of the annotations: [`FacadePattern.java`](../../../src/main/java/org/jpatterns/gof/FacadePattern.java)
- Original JPatterns tests using this pattern: [`FacadeTest.java`](../../../src/test/java/org/jpatterns/gof/FacadeTest.java)
- [Quick reference](../quick-reference.md#facadepattern)

---

← Previous: [Decorator](decorator.md) · Next: [Flyweight](flyweight.md) →
