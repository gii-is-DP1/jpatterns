# Command

**English** · [Español](../../es/patrones/command.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Behavioral |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@CommandPattern` |
| **Also known as** | Action, Transaction |

## Intent

> Encapsulate a request as an object, thereby letting you parameterize clients with different requests, queue or log requests, and support undoable operations.
>
> — GoF, pg 233

## In a nutshell

A request becomes an object with an `execute()` method. Because it is an object, it can be stored, queued, logged, sent elsewhere and, if it knows how, undone.

## When to use it

- Parameterise objects with an action to perform (buttons, menu items, scheduled tasks).
- Specify, queue and execute requests at different times.
- Support undo/redo, or log changes so they can be reapplied.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@CommandPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@CommandPattern.Command` | Interface with the execution operation. Set `undoable = true` when commands can be undone. | classes, interfaces and enums | `undoable` (`boolean`) |
| `@CommandPattern.ConcreteCommand` | Binds a receiver with an action; stores what is needed to undo it. | classes, interfaces and enums | – |
| `@CommandPattern.Invoker` | Asks the command to carry out the request (button, scheduler, history manager). | classes, interfaces and enums | – |
| `@CommandPattern.Receiver` | Knows how to perform the actual work. | classes, interfaces and enums | – |
| `@CommandPattern.Client` | Creates the concrete commands and sets their receivers. | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@CommandPattern` itself

Use the role annotations; the pattern annotation carries metadata about related refactorings (*Extract Method Object*, *Extract Parameter Object*).

### Specific attributes

- **`undoable`** in `@CommandPattern.Command` — `boolean`, default `false`. `true` if the commands of this hierarchy support undo. Default `false`.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class GameCommand {
    <<@Command undoable>>
    +execute()
    +undo()
  }
  class MovePieceCommand { <<@ConcreteCommand>> }
  class Board { <<@Receiver>> }
  class TurnManager {
    <<@Invoker>>
    -history Deque~GameCommand~
    +play(command)
    +undoLast()
  }
  class MatchSession { <<@Client>> }
  GameCommand <|.. MovePieceCommand
  MovePieceCommand --> Board : receiver
  TurnManager o--> GameCommand
  MatchSession ..> MovePieceCommand : creates
```

Original structure diagram (GoF notation):

![CommandStructure](../../../src/main/java/org/jpatterns/gof/doc-files/CommandStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`CommandExampleTest.java`](../../../src/test/java/org/jpatterns/examples/command/CommandExampleTest.java).

```java
package org.jpatterns.examples.command;

import org.jpatterns.gof.CommandPattern;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.Assert.assertEquals;

@CommandPattern.Command(undoable = true)
interface GameCommand {
  void execute();
  void undo();
}

@CommandPattern.Receiver(comment = "Knows how to actually perform the operations")
class Board {
  private final String[][] cells = new String[8][8];

  void put(String piece, int r, int c) { cells[r][c] = piece; }
  String remove(int r, int c) { String p = cells[r][c]; cells[r][c] = null; return p; }
  String at(int r, int c) { return cells[r][c]; }
}

@CommandPattern.ConcreteCommand(participants = Board.class)
class MovePieceCommand implements GameCommand {
  private final Board board;
  private final int fromR, fromC, toR, toC;
  private String captured;

  MovePieceCommand(Board board, int fromR, int fromC, int toR, int toC) {
    this.board = board;
    this.fromR = fromR;
    this.fromC = fromC;
    this.toR = toR;
    this.toC = toC;
  }

  public void execute() {
    captured = board.remove(toR, toC);
    board.put(board.remove(fromR, fromC), toR, toC);
  }

  public void undo() {
    board.put(board.remove(toR, toC), fromR, fromC);
    if (captured != null) {
      board.put(captured, toR, toC);
    }
  }
}

@CommandPattern.Invoker(comment = "Executes commands and keeps the history for undo")
class TurnManager {
  private final Deque<GameCommand> history = new ArrayDeque<GameCommand>();

  void play(GameCommand command) {
    command.execute();
    history.push(command);
  }

  void undoLast() {
    if (!history.isEmpty()) {
      history.pop().undo();
    }
  }
}

@CommandPattern.Client(comment = "Creates the concrete commands and configures their receiver")
class MatchSession {
  final Board board = new Board();
  final TurnManager turns = new TurnManager();

  void move(int fromR, int fromC, int toR, int toC) {
    turns.play(new MovePieceCommand(board, fromR, fromC, toR, toC));
  }
}

public class CommandExampleTest {
  @Test
  public void commandsCanBeExecutedAndUndone() {
    MatchSession session = new MatchSession();
    session.board.put("white-pawn", 1, 0);
    session.move(1, 0, 3, 0);
    assertEquals("white-pawn", session.board.at(3, 0));
    session.turns.undoLast();
    assertEquals("white-pawn", session.board.at(1, 0));
  }
}
```

## In Java and Spring

- `Runnable` and `Callable` are command interfaces; an `ExecutorService` is an invoker.
- Swing `Action` objects shared by buttons and menu items (see `CommandGUIActionTest` in this repository).
- Undo/redo of moves in a board game.

## Common mistakes

- Commands that contain all the business logic instead of delegating to a receiver.
- Lambdas can be concrete commands, but a lambda cannot be annotated: annotate the functional interface as `@CommandPattern.Command`.

## Related patterns

- [Composite](composite.md) (`@CompositePattern`)
- [Memento](memento.md) (`@MementoPattern`)
- [Prototype](prototype.md) (`@PrototypePattern`)

## See also

- Source code and Javadoc of the annotations: [`CommandPattern.java`](../../../src/main/java/org/jpatterns/gof/CommandPattern.java)
- Original JPatterns tests using this pattern: [`CommandTest.java`](../../../src/test/java/org/jpatterns/gof/CommandTest.java), [`CommandGUIActionTest.java`](../../../src/test/java/org/jpatterns/gof/CommandGUIActionTest.java)
- [Quick reference](../quick-reference.md#commandpattern)

---

← Previous: [Chain of Responsibility](chain-of-responsibility.md) · Next: [Interpreter](interpreter.md) →
