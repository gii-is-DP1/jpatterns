# Null Object

**English** · [Español](../../es/patrones/null-object.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Behavioral |
| **Source** | Martin, Riehle & Buschmann (eds.), *Pattern Languages of Program Design 3* (1997) |
| **Package** | `org.jpatterns.plopd` |
| **Pattern annotation** | `@NullObjectPattern` |

## Intent

> A Null Object provides a surrogate for another object that shares the same interface but does nothing.  Thus, the Null Object encapsulates the implementation decisions of how to do nothing and hides those details from its collaborators.
>
> — PLoPD3, pg 5

## In a nutshell

Instead of using `null` to represent "nothing", use an object of the same interface whose methods do nothing (or return neutral values). Clients no longer need `if (x != null)` checks.

## When to use it

- An object needs a collaborator that may be absent, and "absent" means "do nothing".
- You want to remove repeated null checks from clients.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@NullObjectPattern` | The pattern as a whole (see below) | classes, interfaces and enums; fields; local variables | – |
| `@NullObjectPattern.AbstractObject` | Interface (or abstract class) shared by the real and the null objects. | classes, interfaces and enums | – |
| `@NullObjectPattern.RealObject` | Implementation that really does something. | classes, interfaces and enums | – |
| `@NullObjectPattern.NullObject` | Implementation that does nothing (neutral behaviour). Often a singleton, since it is stateless. | classes, interfaces and enums | – |
| `@NullObjectPattern.Client` | Uses the AbstractObject without null checks. Can be placed on a type, a field or a local variable. | classes, interfaces and enums; fields; local variables | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@NullObjectPattern` itself

`@NullObjectPattern` can also be placed on a field or local variable that holds the null object. Source: *Pattern Languages of Program Design 3* (PLoPD3).

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class TurnTimer {
    <<@AbstractObject>>
    +start(player)
    +remainingSeconds() int
  }
  class CountdownTimer { <<@RealObject>> }
  class NoTimer { <<@NullObject>> }
  class MatchClock { <<@Client>> }
  TurnTimer <|.. CountdownTimer
  TurnTimer <|.. NoTimer
  MatchClock o--> TurnTimer : timer
```

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`NullObjectExampleTest.java`](../../../src/test/java/org/jpatterns/examples/nullobject/NullObjectExampleTest.java).

```java
package org.jpatterns.examples.nullobject;

import org.jpatterns.plopd.NullObjectPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

@NullObjectPattern.AbstractObject
interface TurnTimer {
  void start(String player);
  int remainingSeconds();
}

@NullObjectPattern.RealObject
class CountdownTimer implements TurnTimer {
  private final int seconds;
  private int remaining;

  CountdownTimer(int seconds) { this.seconds = seconds; }

  public void start(String player) { remaining = seconds; }
  public int remainingSeconds() { return remaining; }
}

@NullObjectPattern.NullObject(comment = "Casual matches have no timer: it does nothing, safely")
final class NoTimer implements TurnTimer {
  static final NoTimer INSTANCE = new NoTimer(); // stateless, so it can be shared

  private NoTimer() { }

  public void start(String player) { }
  public int remainingSeconds() { return Integer.MAX_VALUE; }
}

@NullObjectPattern.Client
class MatchClock {
  @NullObjectPattern.Client(comment = "Never null: no 'if (timer != null)' checks needed")
  private final TurnTimer timer;

  MatchClock(TurnTimer timer) { this.timer = timer; }

  String nextTurn(String player) {
    timer.start(player);
    return player + " has " + timer.remainingSeconds() + "s";
  }
}

public class NullObjectExampleTest {
  @Test
  public void theClientDoesNotNeedNullChecks() {
    assertEquals("ana has 30s", new MatchClock(new CountdownTimer(30)).nextTurn("ana"));
    assertEquals("ana has " + Integer.MAX_VALUE + "s",
        new MatchClock(NoTimer.INSTANCE).nextTurn("ana"));
  }
}
```

## In Java and Spring

- `Collections.emptyList()`, `OutputStream.nullOutputStream()` (Java 11), SLF4J's `NOPLogger`.
- `Optional` solves a related problem (making absence explicit) but is not a Null Object: the client still has to decide what to do.

## Common mistakes

- A null object that hides real errors ("doing nothing" must be a valid behaviour, not a way to swallow failures).
- Returning a null object where the caller needs to know that there is no value.

## Related patterns

- [Flyweight](flyweight.md) (`@FlyweightPattern`)
- [Strategy](strategy.md) (`@StrategyPattern`)
- [Singleton](singleton.md) (`@SingletonPattern`)

## See also

- Source code and Javadoc of the annotations: [`NullObjectPattern.java`](../../../src/main/java/org/jpatterns/plopd/NullObjectPattern.java)
- Original JPatterns tests using this pattern: [`NullObjectTest.java`](../../../src/test/java/org/jpatterns/plopd/NullObjectTest.java)
- [Quick reference](../quick-reference.md#nullobjectpattern)

---

← Previous: [Model-View-Controller (MVC)](model-view-controller.md)
