# State

**English** · [Español](../../es/patrones/state.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Behavioral |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@StatePattern` |
| **Also known as** | Objects for States |

## Intent

> Allow an object to alter its behavior when its internal state changes. The object will appear to change its class.
>
> — GoF, pg 305

## In a nutshell

Each state of an object becomes a class; the object (context) delegates the state-dependent behaviour to its current state object and changes that object when it changes state, replacing big `switch`/`if` blocks.

## When to use it

- An object's behaviour depends on its state and must change at runtime.
- Operations have large conditional statements that depend on the state (e.g. `switch (status)` in many methods).

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@StatePattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@StatePattern.Context` | The object whose behaviour changes; holds the current state and delegates to it. | classes, interfaces and enums | – |
| `@StatePattern.State` | Interface of the state-dependent behaviour. | classes, interfaces and enums | – |
| `@StatePattern.ConcreteState` | Behaviour for one state; usually decides which state comes next. | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@StatePattern` itself

`@StatePattern` can mark an `enum` that implements the states with constant-specific methods, if you do not use separate classes.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class Match {
    <<@Context>>
    -state MatchState
    +join(player)
    +finish()
  }
  class MatchState {
    <<@State>>
    +join(match, player) MatchState
    +finish(match) MatchState
  }
  class WaitingForPlayers { <<@ConcreteState>> }
  class InProgress { <<@ConcreteState>> }
  class Finished { <<@ConcreteState>> }
  Match o--> MatchState : state
  MatchState <|.. WaitingForPlayers
  MatchState <|.. InProgress
  MatchState <|.. Finished
```

Original structure diagram (GoF notation):

![StateStructure](../../../src/main/java/org/jpatterns/gof/doc-files/StateStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`StateExampleTest.java`](../../../src/test/java/org/jpatterns/examples/state/StateExampleTest.java).

```java
package org.jpatterns.examples.state;

import org.jpatterns.gof.StatePattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

@StatePattern.State
interface MatchState {
  MatchState join(Match match, String player);
  MatchState finish(Match match);
  String name();
}

@StatePattern.Context(comment = "Delegates the state-dependent behaviour to its current state")
class Match {
  private MatchState state = new WaitingForPlayers();
  int players;

  void join(String player) { state = state.join(this, player); }
  void finish() { state = state.finish(this); }
  String status() { return state.name(); }
}

@StatePattern.ConcreteState
class WaitingForPlayers implements MatchState {
  public MatchState join(Match m, String player) {
    m.players++;
    return m.players == 2 ? new InProgress() : this;
  }
  public MatchState finish(Match m) { throw new IllegalStateException("Not started"); }
  public String name() { return "WAITING"; }
}

@StatePattern.ConcreteState
class InProgress implements MatchState {
  public MatchState join(Match m, String player) { throw new IllegalStateException("Match is full"); }
  public MatchState finish(Match m) { return new Finished(); }
  public String name() { return "IN_PROGRESS"; }
}

@StatePattern.ConcreteState
class Finished implements MatchState {
  public MatchState join(Match m, String player) { throw new IllegalStateException("Match is over"); }
  public MatchState finish(Match m) { return this; }
  public String name() { return "FINISHED"; }
}

public class StateExampleTest {
  @Test
  public void behaviourChangesWithTheState() {
    Match match = new Match();
    match.join("ana");
    assertEquals("WAITING", match.status());
    match.join("luis");
    assertEquals("IN_PROGRESS", match.status());
    match.finish();
    assertEquals("FINISHED", match.status());
  }

  @Test(expected = IllegalStateException.class)
  public void aFinishedMatchCannotBeJoined() {
    Match match = new Match();
    match.join("ana");
    match.join("luis");
    match.finish();
    match.join("eva");
  }
}
```

## In Java and Spring

- The lifecycle of a match, an order or a turn (waiting, in progress, finished...).
- An `enum` with abstract methods implemented by each constant is a compact Java version.
- Spring Statemachine for complex lifecycles. In JPA, persist the state as an enum column and rebuild the state object from it.

## Common mistakes

- Confusing it with Strategy: the structure is the same, but in State the states know each other and change automatically; in Strategy the client chooses the algorithm.
- Having an enum `status` field and a `switch` in every method is the problem this pattern solves, not the pattern itself.

## Related patterns

- [Flyweight](flyweight.md) (`@FlyweightPattern`)
- [Singleton](singleton.md) (`@SingletonPattern`)

## See also

- Source code and Javadoc of the annotations: [`StatePattern.java`](../../../src/main/java/org/jpatterns/gof/StatePattern.java)
- [Quick reference](../quick-reference.md#statepattern)

---

← Previous: [Observer](observer.md) · Next: [Strategy](strategy.md) →
