# Mediator

**English** · [Español](../../es/patrones/mediator.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Behavioral |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@MediatorPattern` |

## Intent

> Define an object that encapsulates how a set of objects interact. Mediator promotes loose coupling by keeping objects from referring to each other explicitly, and it lets you vary their interaction independently.
>
> — GoF, pg 273

## In a nutshell

Instead of objects talking to each other directly (many-to-many), they talk to a mediator that encapsulates the interaction rules (one-to-many). Colleagues only know the mediator.

## When to use it

- A set of objects communicate in well-defined but complex ways, and the dependencies are hard to understand.
- Reusing an object is difficult because it refers to many others.
- Behaviour distributed between several classes should be customisable without lots of subclassing.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@MediatorPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@MediatorPattern.Mediator` | Interface for communicating with the colleagues. | classes, interfaces and enums | – |
| `@MediatorPattern.ConcreteMediator` | Implements the cooperative behaviour; knows and coordinates the colleagues. | classes, interfaces and enums | – |
| `@MediatorPattern.Colleague` | Abstract type of the objects that communicate through the mediator. | classes, interfaces and enums | – |
| `@MediatorPattern.ConcreteColleague` | Each object that communicates through the mediator instead of with other colleagues. | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@MediatorPattern` itself

`@MediatorPattern` can mark the client that creates the mediator and registers the colleagues.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class Lobby {
    <<@Mediator>>
    +join(member)
    +broadcast(from, message)
  }
  class GameLobby { <<@ConcreteMediator>> }
  class LobbyMember {
    <<@Colleague>>
    #lobby Lobby
    +say(message)
  }
  class Player { <<@ConcreteColleague>> }
  class Spectator { <<@ConcreteColleague>> }
  Lobby <|.. GameLobby
  LobbyMember <|-- Player
  LobbyMember <|-- Spectator
  LobbyMember --> Lobby
  GameLobby o--> "*" LobbyMember
```

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`MediatorExampleTest.java`](../../../src/test/java/org/jpatterns/examples/mediator/MediatorExampleTest.java).

```java
package org.jpatterns.examples.mediator;

import org.jpatterns.gof.MediatorPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@MediatorPattern.Mediator
interface Lobby {
  void join(LobbyMember member);
  void broadcast(LobbyMember from, String message);
}

@MediatorPattern.Colleague(comment = "Members only know the lobby, never each other")
abstract class LobbyMember {
  protected final Lobby lobby;
  final String name;
  final List<String> inbox = new ArrayList<String>();

  LobbyMember(Lobby lobby, String name) {
    this.lobby = lobby;
    this.name = name;
    lobby.join(this);
  }

  void say(String message) { lobby.broadcast(this, message); }

  abstract void receive(String from, String message);
}

@MediatorPattern.ConcreteColleague
class Player extends LobbyMember {
  Player(Lobby lobby, String name) { super(lobby, name); }
  void receive(String from, String message) { inbox.add(from + ": " + message); }
}

@MediatorPattern.ConcreteColleague
class Spectator extends LobbyMember {
  Spectator(Lobby lobby, String name) { super(lobby, name); }
  void receive(String from, String message) { inbox.add("(watching) " + from + ": " + message); }
}

@MediatorPattern.ConcreteMediator(
    participants = {Player.class, Spectator.class},
    comment = "Encapsulates the interaction rules: spectators cannot talk to players")
class GameLobby implements Lobby {
  private final List<LobbyMember> members = new ArrayList<LobbyMember>();

  public void join(LobbyMember member) { members.add(member); }

  public void broadcast(LobbyMember from, String message) {
    for (LobbyMember m : members) {
      boolean allowed = !(from instanceof Spectator) || m instanceof Spectator;
      if (m != from && allowed) {
        m.receive(from.name, message);
      }
    }
  }
}

public class MediatorExampleTest {
  @Test
  public void theMediatorDecidesWhoReceivesEachMessage() {
    Lobby lobby = new GameLobby();
    Player ana = new Player(lobby, "ana");
    Player luis = new Player(lobby, "luis");
    Spectator eva = new Spectator(lobby, "eva");
    ana.say("ready?");
    eva.say("go ana!");
    assertEquals("ana: ready?", luis.inbox.get(0));
    assertEquals(1, luis.inbox.size());
    assertTrue(eva.inbox.contains("(watching) ana: ready?"));
  }
}
```

## In Java and Spring

- A chat room, a game lobby, or a form whose fields enable/disable each other.
- Spring's `ApplicationEventPublisher` lets beans communicate without referencing each other (closer to Observer, but with the same decoupling goal).
- The `DispatcherServlet` of Spring MVC coordinates handler mappings, adapters and view resolvers.

## Common mistakes

- A mediator that knows everything and does everything (*god object*).
- Confusing it with Facade: a facade simplifies access to a subsystem and the communication goes one way; with a mediator the colleagues talk *through* it in both directions.

## Related patterns

- [Facade](facade.md) (`@FacadePattern`)
- [Observer](observer.md) (`@ObserverPattern`)

## See also

- Source code and Javadoc of the annotations: [`MediatorPattern.java`](../../../src/main/java/org/jpatterns/gof/MediatorPattern.java)
- [Quick reference](../quick-reference.md#mediatorpattern)

---

← Previous: [Iterator](iterator.md) · Next: [Memento](memento.md) →
