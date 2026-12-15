# Observer

**English** · [Español](../../es/patrones/observer.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Behavioral |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@ObserverPattern` |
| **Also known as** | Dependents, Publish-Subscribe |

## Intent

> Define a one-to-many dependency between objects so that when one object changes state, all its dependents are notified and updated automatically.
>
> — GoF, pg 293

## In a nutshell

Observers subscribe to a subject; when the subject changes it notifies all of them automatically. The subject only knows the observers through a small interface, so new observers can be added without changing it.

## When to use it

- A change to one object requires changing others, and you do not know how many.
- An object should notify others without making assumptions about who they are.
- Event-driven designs: notifications, real-time updates, achievements, statistics.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@ObserverPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@ObserverPattern.Subject` | Knows its observers and provides the operations to attach, detach and notify them. | classes, interfaces and enums | – |
| `@ObserverPattern.ConcreteSubject` | Stores the state of interest and sends the notification when it changes. | classes, interfaces and enums | – |
| `@ObserverPattern.Observer` | Interface with the update/notification operation. | classes, interfaces and enums | – |
| `@ObserverPattern.ConcreteObserver` | Reacts to the notifications. | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@ObserverPattern` itself

`@ObserverPattern` can mark the class that wires subjects and observers, or an event class.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class ObservableMatch {
    <<@Subject>>
    +subscribe(listener)
    +unsubscribe(listener)
    #notifyFinished(winner)
  }
  class ChessMatch { <<@ConcreteSubject>> }
  class MatchListener {
    <<@Observer>>
    +matchFinished(winner)
  }
  class Leaderboard { <<@ConcreteObserver>> }
  class AchievementTracker { <<@ConcreteObserver>> }
  ObservableMatch <|-- ChessMatch
  ObservableMatch o--> "*" MatchListener : observers
  MatchListener <|.. Leaderboard
  MatchListener <|.. AchievementTracker
```

Original structure diagram (GoF notation):

![ObserverStructure](../../../src/main/java/org/jpatterns/gof/doc-files/ObserverStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`ObserverExampleTest.java`](../../../src/test/java/org/jpatterns/examples/observer/ObserverExampleTest.java).

```java
package org.jpatterns.examples.observer;

import org.jpatterns.gof.ObserverPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

@ObserverPattern.Observer
interface MatchListener {
  void matchFinished(String winner);
}

@ObserverPattern.Subject(comment = "Keeps the list of observers and notifies them")
abstract class ObservableMatch {
  private final List<MatchListener> listeners = new ArrayList<MatchListener>();

  void subscribe(MatchListener l) { listeners.add(l); }
  void unsubscribe(MatchListener l) { listeners.remove(l); }

  protected void notifyFinished(String winner) {
    for (MatchListener l : listeners) {
      l.matchFinished(winner);
    }
  }
}

@ObserverPattern.ConcreteSubject
class ChessMatch extends ObservableMatch {
  void checkmateBy(String player) {
    // ... update the state of the match ...
    notifyFinished(player);
  }
}

@ObserverPattern.ConcreteObserver
class Leaderboard implements MatchListener {
  final List<String> winners = new ArrayList<String>();
  public void matchFinished(String winner) { winners.add(winner); }
}

@ObserverPattern.ConcreteObserver
class AchievementTracker implements MatchListener {
  int victories;
  public void matchFinished(String winner) { victories++; }
}

public class ObserverExampleTest {
  @Test
  public void allObserversAreNotified() {
    ChessMatch match = new ChessMatch();
    Leaderboard board = new Leaderboard();
    AchievementTracker tracker = new AchievementTracker();
    match.subscribe(board);
    match.subscribe(tracker);
    match.checkmateBy("ana");
    assertEquals("ana", board.winners.get(0));
    assertEquals(1, tracker.victories);
  }
}
```

## In Java and Spring

- `java.beans.PropertyChangeListener`/`PropertyChangeSupport`, Swing/AWT listeners.
- Spring: `ApplicationEventPublisher.publishEvent(...)` + `@EventListener` methods (the publisher does not know the listeners).
- WebSocket/STOMP messages that push updates to the frontend when a match changes.
- `java.util.Observer`/`Observable` are deprecated since Java 9: do not use them.

## Common mistakes

- Forgetting to unsubscribe (memory leaks, notifications to dead objects).
- Observers that modify the subject inside the notification, causing cascades or infinite loops.
- With `@EventListener` the listener is a method; annotate its class as `@ObserverPattern.ConcreteObserver` and the publishing class as `@ObserverPattern.ConcreteSubject`.

## Related patterns

- [Mediator](mediator.md) (`@MediatorPattern`)
- [Singleton](singleton.md) (`@SingletonPattern`)

## See also

- Source code and Javadoc of the annotations: [`ObserverPattern.java`](../../../src/main/java/org/jpatterns/gof/ObserverPattern.java)
- [Quick reference](../quick-reference.md#observerpattern)

---

← Previous: [Memento](memento.md) · Next: [State](state.md) →
