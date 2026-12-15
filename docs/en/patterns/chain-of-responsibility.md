# Chain of Responsibility

**English** · [Español](../../es/patrones/chain-of-responsibility.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Behavioral |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@ChainOfResponsibilityPattern` |

## Intent

> Avoid coupling the sender of a request to its receiver by giving more than one object a chance to handle the request. Chain the receiving objects and pass the request along the chain until an object handles it.
>
> — GoF, pg 223

## In a nutshell

Handlers are linked in a chain; a request travels along it until one handler deals with it (or every handler gets a chance to act). The sender does not know which handler will process the request.

## When to use it

- More than one object may handle a request and the handler is not known a priori.
- You want to issue a request to one of several objects without specifying the receiver explicitly.
- The set of handlers (and their order) should be configurable.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@ChainOfResponsibilityPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@ChainOfResponsibilityPattern.Handler` | Interface or abstract class that handles requests and (optionally) knows its successor. | classes, interfaces and enums | – |
| `@ChainOfResponsibilityPattern.ConcreteHandler` | Handles the requests it is responsible for and forwards the rest. Set `defaultHandler = true` on the handler that ends the chain. | classes, interfaces and enums | `defaultHandler` (`boolean`) |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@ChainOfResponsibilityPattern` itself

`@ChainOfResponsibilityPattern` can mark the client that assembles the chain.

### Specific attributes

- **`defaultHandler`** in `@ChainOfResponsibilityPattern.ConcreteHandler` — `boolean`, default `false`. `true` for the handler that is used when no other handler deals with the request (usually the last one in the chain). Default `false`.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class MoveValidator {
    <<@Handler>>
    -next MoveValidator
    +linkWith(next) MoveValidator
    +validate(move) String
  }
  class InsideBoardValidator { <<@ConcreteHandler>> }
  class TurnValidator { <<@ConcreteHandler>> }
  class AcceptAllValidator { <<@ConcreteHandler default>> }
  MoveValidator <|-- InsideBoardValidator
  MoveValidator <|-- TurnValidator
  MoveValidator <|-- AcceptAllValidator
  MoveValidator o--> MoveValidator : next
```

Original structure diagram (GoF notation):

![ChainOfResponsibilityStructure](../../../src/main/java/org/jpatterns/gof/doc-files/ChainOfResponsibilityStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`ChainOfResponsibilityExampleTest.java`](../../../src/test/java/org/jpatterns/examples/chainofresponsibility/ChainOfResponsibilityExampleTest.java).

```java
package org.jpatterns.examples.chainofresponsibility;

import org.jpatterns.gof.ChainOfResponsibilityPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

class Move {
  final String player;
  final int row;
  final int column;

  Move(String player, int row, int column) {
    this.player = player;
    this.row = row;
    this.column = column;
  }
}

@ChainOfResponsibilityPattern.Handler(comment = "Each validator either rejects the move or passes it on")
abstract class MoveValidator {
  private MoveValidator next;

  MoveValidator linkWith(MoveValidator next) {
    this.next = next;
    return next;
  }

  String validate(Move move) {
    return next == null ? "OK" : next.validate(move);
  }
}

@ChainOfResponsibilityPattern.ConcreteHandler
class InsideBoardValidator extends MoveValidator {
  String validate(Move m) {
    if (m.row < 0 || m.row > 7 || m.column < 0 || m.column > 7) {
      return "Outside the board";
    }
    return super.validate(m);
  }
}

@ChainOfResponsibilityPattern.ConcreteHandler
class TurnValidator extends MoveValidator {
  private final String playerInTurn;

  TurnValidator(String playerInTurn) { this.playerInTurn = playerInTurn; }

  String validate(Move m) {
    if (!m.player.equals(playerInTurn)) {
      return "Not your turn";
    }
    return super.validate(m);
  }
}

@ChainOfResponsibilityPattern.ConcreteHandler(
    defaultHandler = true,
    comment = "Last link: accepts whatever reached the end of the chain")
class AcceptAllValidator extends MoveValidator {
  String validate(Move m) { return "OK"; }
}

public class ChainOfResponsibilityExampleTest {
  @Test
  public void theRequestTravelsAlongTheChain() {
    MoveValidator chain = new InsideBoardValidator();
    chain.linkWith(new TurnValidator("ana")).linkWith(new AcceptAllValidator());
    assertEquals("Outside the board", chain.validate(new Move("ana", 9, 0)));
    assertEquals("Not your turn", chain.validate(new Move("luis", 1, 1)));
    assertEquals("OK", chain.validate(new Move("ana", 1, 1)));
  }
}
```

## In Java and Spring

- Servlet filters: each `Filter` calls `chain.doFilter(...)` to pass the request on.
- Spring Security: the `SecurityFilterChain` (a JWT authentication filter is one of its links).
- Spring MVC `HandlerInterceptor`s and the exception resolvers (`HandlerExceptionResolver`).

## Common mistakes

- A chain where nobody handles the request and it is silently lost: consider a default handler.
- Calling a simple loop over a list of validators a chain: it is a valid variation, but then handlers do not decide whether to continue; explain it in `comment`.

## Related patterns

- [Composite](composite.md) (`@CompositePattern`)

## See also

- Source code and Javadoc of the annotations: [`ChainOfResponsibilityPattern.java`](../../../src/main/java/org/jpatterns/gof/ChainOfResponsibilityPattern.java)
- Original JPatterns tests using this pattern: [`ChainOfResponsibilityTest.java`](../../../src/test/java/org/jpatterns/gof/ChainOfResponsibilityTest.java)
- [Quick reference](../quick-reference.md#chainofresponsibilitypattern)

---

← Previous: [Proxy](proxy.md) · Next: [Command](command.md) →
