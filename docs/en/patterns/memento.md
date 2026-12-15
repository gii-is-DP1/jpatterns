# Memento

**English** · [Español](../../es/patrones/memento.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Behavioral |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@MementoPattern` |
| **Also known as** | Token |

## Intent

> Without violating encapsulation, capture and externalize an object's internal state so that the object can be restored to this state later.
>
> — GoF, pg 283

## In a nutshell

An object (originator) produces a snapshot of its own state (memento) that someone else (caretaker) keeps without being able to look inside. Later the originator can restore itself from the snapshot.

## When to use it

- A snapshot of (part of) an object's state must be saved so it can be restored later (undo, checkpoints, save game).
- A direct interface to obtain the state would expose implementation details and break encapsulation.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@MementoPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@MementoPattern.Originator` | Creates mementos of its current state and uses them to restore itself. | classes, interfaces and enums | – |
| `@MementoPattern.Memento` | The *narrow* interface of the snapshot seen by the caretaker (it exposes nothing, or almost nothing). | classes, interfaces and enums | – |
| `@MementoPattern.MementoImpl` **(not in 0.0.1)** | The implementation of the memento that stores the state; only the originator can access it (typically a private nested class). **Not available in JPatterns 0.0.1** (the version in Maven Central): there, annotate the implementation with `@MementoPattern.Memento` as well and explain it in `comment`, as the example does. | classes, interfaces and enums | – |
| `@MementoPattern.Caretaker` | Keeps the mementos (e.g. an undo stack) but never operates on or examines their content. | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@MementoPattern` itself

`@MementoPattern` can mark a client that coordinates originator and caretaker.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class TicTacToeBoard {
    <<@Originator>>
    +save() BoardSnapshot
    +restore(snapshot)
  }
  class BoardSnapshot { <<@Memento>> }
  class Snapshot {
    <<@Memento>>
    -savedCells char[]
  }
  class UndoStack {
    <<@Caretaker>>
    +push(snapshot)
    +pop() BoardSnapshot
  }
  BoardSnapshot <|.. Snapshot
  TicTacToeBoard ..> Snapshot : creates
  UndoStack o--> "*" BoardSnapshot
```

Original structure diagram (GoF notation):

![MementoStructure](../../../src/main/java/org/jpatterns/gof/doc-files/MementoStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`MementoExampleTest.java`](../../../src/test/java/org/jpatterns/examples/memento/MementoExampleTest.java).

```java
package org.jpatterns.examples.memento;

import org.jpatterns.gof.MementoPattern;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

import static org.junit.Assert.assertEquals;

@MementoPattern.Memento(comment = "Narrow interface: the caretaker cannot read or change the state")
interface BoardSnapshot {
}

@MementoPattern.Originator
class TicTacToeBoard {
  private char[] cells = "         ".toCharArray();

  void mark(int cell, char symbol) { cells[cell] = symbol; }

  String asText() { return new String(cells); }

  BoardSnapshot save() { return new Snapshot(cells); }

  void restore(BoardSnapshot snapshot) { cells = ((Snapshot) snapshot).copyOfCells(); }

  @MementoPattern.Memento(comment = "Implementation with the wide interface, only accessible to the originator")
  private static final class Snapshot implements BoardSnapshot {
    private final char[] savedCells;

    Snapshot(char[] cells) { savedCells = Arrays.copyOf(cells, cells.length); }

    char[] copyOfCells() { return Arrays.copyOf(savedCells, savedCells.length); }
  }
}

@MementoPattern.Caretaker(comment = "Stores snapshots without looking inside them")
class UndoStack {
  private final Deque<BoardSnapshot> snapshots = new ArrayDeque<BoardSnapshot>();

  void push(BoardSnapshot s) { snapshots.push(s); }
  BoardSnapshot pop() { return snapshots.pop(); }
}

public class MementoExampleTest {
  @Test
  public void theOriginatorCanBeRestoredToAPreviousState() {
    TicTacToeBoard board = new TicTacToeBoard();
    UndoStack undo = new UndoStack();
    board.mark(4, 'X');
    undo.push(board.save());
    board.mark(0, 'O');
    board.restore(undo.pop());
    assertEquals("    X    ", board.asText());
  }
}
```

## In Java and Spring

- Save/load a game, undo in an editor, checkpoints of a long computation.
- Serialisation (`Serializable`) is often used to produce the snapshot, but then encapsulation depends on who can deserialise it.

## Common mistakes

- Mementos with public getters and setters: the caretaker could modify the state and encapsulation is broken.
- Storing references to mutable objects instead of copies: the snapshot changes when the originator changes.

## Related patterns

- [Command](command.md) (`@CommandPattern`)
- [Iterator](iterator.md) (`@IteratorPattern`)

## See also

- Source code and Javadoc of the annotations: [`MementoPattern.java`](../../../src/main/java/org/jpatterns/gof/MementoPattern.java)
- [Quick reference](../quick-reference.md#mementopattern)

---

← Previous: [Mediator](mediator.md) · Next: [Observer](observer.md) →
