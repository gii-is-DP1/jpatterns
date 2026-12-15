# Visitor

**English** · [Español](../../es/patrones/visitor.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Behavioral |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@VisitorPattern` |

## Intent

> Represent an operation to be performed on the elements of an object structure. Visitor lets you define a new operation without changing the classes of the elements on which it operates.
>
> — GoF, pg 331

## In a nutshell

Operations over a stable class hierarchy are moved to separate visitor classes. Each element *accepts* a visitor and calls the visit method for its own type (double dispatch), so new operations can be added without touching the elements.

## When to use it

- An object structure contains many classes with different interfaces and you want to perform operations that depend on their concrete classes.
- Many unrelated operations must be performed and you do not want to pollute the element classes.
- The element classes rarely change, but new operations are often added.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@VisitorPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@VisitorPattern.Visitor` | Declares one visit operation per concrete element class. | classes, interfaces and enums | – |
| `@VisitorPattern.ConcreteVisitor` | Implements one operation for every element (value, rendering, export...). | classes, interfaces and enums | – |
| `@VisitorPattern.Element` | Declares `accept(visitor)`. | classes, interfaces and enums | – |
| `@VisitorPattern.ConcreteElement` | Implements `accept` by calling the visit method for its own type. | classes, interfaces and enums | – |
| `@VisitorPattern.ObjectStructure` | Holds the elements and lets a visitor go over them (collection, composite...). | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@VisitorPattern` itself

`@VisitorPattern` can mark the client that applies the visitors.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class ChessPiece {
    <<@Element>>
    +accept(visitor) R
  }
  class Queen { <<@ConcreteElement>> }
  class Rook { <<@ConcreteElement>> }
  class Pawn { <<@ConcreteElement>> }
  class PieceVisitor {
    <<@Visitor>>
    +visitQueen(q) R
    +visitRook(r) R
    +visitPawn(p) R
  }
  class MaterialValue { <<@ConcreteVisitor>> }
  class Notation { <<@ConcreteVisitor>> }
  class Army { <<@ObjectStructure>> }
  ChessPiece <|.. Queen
  ChessPiece <|.. Rook
  ChessPiece <|.. Pawn
  PieceVisitor <|.. MaterialValue
  PieceVisitor <|.. Notation
  Army o--> "*" ChessPiece
```

Original structure diagram (GoF notation):

![VisitorStructure](../../../src/main/java/org/jpatterns/gof/doc-files/VisitorStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`VisitorExampleTest.java`](../../../src/test/java/org/jpatterns/examples/visitor/VisitorExampleTest.java).

```java
package org.jpatterns.examples.visitor;

import org.jpatterns.gof.VisitorPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

@VisitorPattern.Element
interface ChessPiece {
  <R> R accept(PieceVisitor<R> visitor);
}

@VisitorPattern.ConcreteElement
class Queen implements ChessPiece {
  public <R> R accept(PieceVisitor<R> v) { return v.visitQueen(this); }
}

@VisitorPattern.ConcreteElement
class Rook implements ChessPiece {
  public <R> R accept(PieceVisitor<R> v) { return v.visitRook(this); }
}

@VisitorPattern.ConcreteElement
class Pawn implements ChessPiece {
  public <R> R accept(PieceVisitor<R> v) { return v.visitPawn(this); }
}

@VisitorPattern.Visitor(comment = "One visit method per concrete element (double dispatch)")
interface PieceVisitor<R> {
  R visitQueen(Queen q);
  R visitRook(Rook r);
  R visitPawn(Pawn p);
}

@VisitorPattern.ConcreteVisitor(comment = "New operation added without touching the pieces")
class MaterialValue implements PieceVisitor<Integer> {
  public Integer visitQueen(Queen q) { return 9; }
  public Integer visitRook(Rook r) { return 5; }
  public Integer visitPawn(Pawn p) { return 1; }
}

@VisitorPattern.ConcreteVisitor
class Notation implements PieceVisitor<String> {
  public String visitQueen(Queen q) { return "Q"; }
  public String visitRook(Rook r) { return "R"; }
  public String visitPawn(Pawn p) { return ""; }
}

@VisitorPattern.ObjectStructure(comment = "Lets a visitor go over all its elements")
class Army {
  private final List<ChessPiece> pieces = new ArrayList<ChessPiece>();

  Army add(ChessPiece p) {
    pieces.add(p);
    return this;
  }

  int totalValue() {
    int total = 0;
    MaterialValue value = new MaterialValue();
    for (ChessPiece p : pieces) {
      total += p.accept(value);
    }
    return total;
  }
}

public class VisitorExampleTest {
  @Test
  public void visitorsAddOperationsToAStableHierarchy() {
    Army army = new Army().add(new Queen()).add(new Rook()).add(new Pawn()).add(new Pawn());
    assertEquals(16, army.totalValue());
    assertEquals("R", new Rook().accept(new Notation()));
  }
}
```

## In Java and Spring

- `java.nio.file.FileVisitor` with `Files.walkFileTree(...)`.
- `javax.lang.model.element.ElementVisitor` (annotation processors) and the visitors of compilers/AST libraries.
- Since Java 21, `sealed` interfaces with pattern-matching `switch` are an alternative to Visitor.

## Common mistakes

- Using `instanceof` chains inside the visitor instead of double dispatch.
- Applying it to a hierarchy that changes often: every new element class forces changing all the visitors.

## Related patterns

- [Composite](composite.md) (`@CompositePattern`)
- [Interpreter](interpreter.md) (`@InterpreterPattern`)

## See also

- Source code and Javadoc of the annotations: [`VisitorPattern.java`](../../../src/main/java/org/jpatterns/gof/VisitorPattern.java)
- [Quick reference](../quick-reference.md#visitorpattern)

---

← Previous: [Template Method](template-method.md) · Next: [Business Delegate](business-delegate.md) →
