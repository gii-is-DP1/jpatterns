# Bridge

**English** · [Español](../../es/patrones/bridge.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Structural |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@BridgePattern` |
| **Also known as** | Handle/Body |

## Intent

> Decouple an abstraction from its implementation so that the two can vary independently.
>
> — GoF, pg 151

## In a nutshell

Two hierarchies instead of one: the *abstraction* (what is done) holds a reference to an *implementor* (how it is done). Both can be extended independently, avoiding a combinatorial explosion of subclasses.

## When to use it

- You want to avoid a permanent binding between an abstraction and its implementation (e.g. choose it at runtime).
- Both the abstractions and their implementations should be extensible by subclassing.
- Otherwise you would end up with classes such as EmailTurnNotification, AppTurnNotification, EmailAchievementNotification...

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@BridgePattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@BridgePattern.Abstraction` | Defines the high-level interface and keeps the reference (the bridge) to an implementor. | classes, interfaces and enums | – |
| `@BridgePattern.RefinedAbstraction` | Extends the abstraction. | classes, interfaces and enums | – |
| `@BridgePattern.Implementor` | Interface of the low-level implementation operations. | classes, interfaces and enums | – |
| `@BridgePattern.ConcreteImplementor` | A concrete implementation (platform, channel, driver...). | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@BridgePattern` itself

Prefer the four role annotations; `@BridgePattern` can mark the client that wires abstraction and implementor.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class Notification {
    <<@Abstraction>>
    #channel MessageChannel
    +send(player)*
  }
  class YourTurnNotification { <<@RefinedAbstraction>> }
  class AchievementNotification { <<@RefinedAbstraction>> }
  class MessageChannel {
    <<@Implementor>>
    +deliver(to, text)
  }
  class EmailChannel { <<@ConcreteImplementor>> }
  class InAppChannel { <<@ConcreteImplementor>> }
  Notification <|-- YourTurnNotification
  Notification <|-- AchievementNotification
  Notification o--> MessageChannel : bridge
  MessageChannel <|.. EmailChannel
  MessageChannel <|.. InAppChannel
```

Original structure diagram (GoF notation):

![BridgeStructure](../../../src/main/java/org/jpatterns/gof/doc-files/BridgeStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`BridgeExampleTest.java`](../../../src/test/java/org/jpatterns/examples/bridge/BridgeExampleTest.java).

```java
package org.jpatterns.examples.bridge;

import org.jpatterns.gof.BridgePattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

@BridgePattern.Implementor(comment = "HOW a message is delivered")
interface MessageChannel {
  void deliver(String to, String text);
}

@BridgePattern.ConcreteImplementor
class EmailChannel implements MessageChannel {
  final List<String> sent = new ArrayList<String>();
  public void deliver(String to, String text) { sent.add("mail:" + to + ":" + text); }
}

@BridgePattern.ConcreteImplementor
class InAppChannel implements MessageChannel {
  final List<String> sent = new ArrayList<String>();
  public void deliver(String to, String text) { sent.add("app:" + to + ":" + text); }
}

@BridgePattern.Abstraction(
    participants = MessageChannel.class,
    comment = "WHAT is notified; holds the bridge to the implementor")
abstract class Notification {
  protected final MessageChannel channel; // the "bridge"

  protected Notification(MessageChannel channel) { this.channel = channel; }

  abstract void send(String player);
}

@BridgePattern.RefinedAbstraction
class YourTurnNotification extends Notification {
  YourTurnNotification(MessageChannel channel) { super(channel); }
  void send(String player) { channel.deliver(player, "It is your turn"); }
}

@BridgePattern.RefinedAbstraction
class AchievementNotification extends Notification {
  private final String achievement;

  AchievementNotification(MessageChannel channel, String achievement) {
    super(channel);
    this.achievement = achievement;
  }

  void send(String player) { channel.deliver(player, "Unlocked: " + achievement); }
}

public class BridgeExampleTest {
  @Test
  public void abstractionsAndImplementorsVaryIndependently() {
    EmailChannel email = new EmailChannel();
    InAppChannel app = new InAppChannel();
    new YourTurnNotification(app).send("ana");
    new AchievementNotification(email, "First win").send("luis");
    assertEquals("app:ana:It is your turn", app.sent.get(0));
    assertEquals("mail:luis:Unlocked: First win", email.sent.get(0));
  }
}
```

## In Java and Spring

- JDBC: your code uses the `java.sql` API (abstraction) and each vendor provides a `Driver` (implementor).
- SLF4J: the logging API is independent of the backend (Logback, Log4j...) that actually writes the logs.
- AWT: each `Component` uses a platform-dependent *peer*.

## Common mistakes

- Confusing it with Adapter: Bridge is designed *up front* so that two hierarchies can evolve; Adapter is applied *afterwards* to make incompatible classes work together.
- Confusing it with Strategy: the structure is similar, but in Bridge the implementor is a structural part of the abstraction, not an interchangeable algorithm chosen by the client.

## Related patterns

- [Abstract Factory](abstract-factory.md) (`@AbstractFactoryPattern`)
- [Adapter](adapter.md) (`@AdapterPattern`)

## See also

- Source code and Javadoc of the annotations: [`BridgePattern.java`](../../../src/main/java/org/jpatterns/gof/BridgePattern.java)
- Original JPatterns tests using this pattern: [`BridgeTest.java`](../../../src/test/java/org/jpatterns/gof/BridgeTest.java)
- [Quick reference](../quick-reference.md#bridgepattern)

---

← Previous: [Adapter](adapter.md) · Next: [Composite](composite.md) →
