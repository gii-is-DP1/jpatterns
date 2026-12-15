# Factory Method

**English** · [Español](../../es/patrones/factory-method.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Creational |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@FactoryMethodPattern` |
| **Also known as** | Virtual Constructor |

## Intent

> Define an interface for creating an object, but let subclasses decide which class to instantiate. Factory Method lets a class defer instantiation to subclasses.
>
> — GoF, pg 107

## In a nutshell

A class declares a creation method and lets its *subclasses* decide which concrete class to instantiate. The rest of the class works with the product through its interface.

## When to use it

- A class cannot anticipate the class of the objects it must create.
- A class wants its subclasses to specify the objects it creates.
- You want to localise the knowledge of which helper subclass is used.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@FactoryMethodPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@FactoryMethodPattern.Creator` | Declares the factory method (usually abstract or with a default) and uses the product it returns. | classes, interfaces and enums | – |
| `@FactoryMethodPattern.ConcreteCreator` | Overrides the factory method to return a concrete product. | classes, interfaces and enums | – |
| `@FactoryMethodPattern.Product` | Interface of the objects created by the factory method. | classes, interfaces and enums | – |
| `@FactoryMethodPattern.ConcreteProduct` | Implementation returned by a concrete creator. | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@FactoryMethodPattern` itself

All roles go on types; there is no method-level annotation for the factory method itself, so name it in the `comment` of `@FactoryMethodPattern.Creator`.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class Game {
    <<@Creator>>
    #createBoard()* Board
    +start() String
  }
  class ChessGame { <<@ConcreteCreator>> }
  class CheckersGame { <<@ConcreteCreator>> }
  class Board { <<@Product>> }
  class ChessBoard { <<@ConcreteProduct>> }
  class CheckersBoard { <<@ConcreteProduct>> }
  Game <|-- ChessGame
  Game <|-- CheckersGame
  Board <|.. ChessBoard
  Board <|.. CheckersBoard
  Game ..> Board : uses
  ChessGame ..> ChessBoard : creates
  CheckersGame ..> CheckersBoard : creates
```

Original structure diagram (GoF notation):

![FactoryMethodStructure](../../../src/main/java/org/jpatterns/gof/doc-files/FactoryMethodStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`FactoryMethodExampleTest.java`](../../../src/test/java/org/jpatterns/examples/factorymethod/FactoryMethodExampleTest.java).

```java
package org.jpatterns.examples.factorymethod;

import org.jpatterns.gof.FactoryMethodPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

@FactoryMethodPattern.Product
interface Board {
  int squares();
}

@FactoryMethodPattern.ConcreteProduct
class ChessBoard implements Board {
  public int squares() { return 64; }
}

@FactoryMethodPattern.ConcreteProduct
class CheckersBoard implements Board {
  public int squares() { return 100; } // international draughts
}

@FactoryMethodPattern.Creator(
    participants = Board.class,
    comment = "createBoard() is the factory method; start() uses it")
abstract class Game {
  // The factory method: subclasses decide which Board to instantiate.
  protected abstract Board createBoard();

  public String start() {
    Board board = createBoard();
    return getClass().getSimpleName() + " on " + board.squares() + " squares";
  }
}

@FactoryMethodPattern.ConcreteCreator(participants = ChessBoard.class)
class ChessGame extends Game {
  protected Board createBoard() { return new ChessBoard(); }
}

@FactoryMethodPattern.ConcreteCreator(participants = CheckersBoard.class)
class CheckersGame extends Game {
  protected Board createBoard() { return new CheckersBoard(); }
}

public class FactoryMethodExampleTest {
  @Test
  public void subclassesDecideWhichProductIsCreated() {
    assertEquals("ChessGame on 64 squares", new ChessGame().start());
    assertEquals("CheckersGame on 100 squares", new CheckersGame().start());
  }
}
```

## In Java and Spring

- `Iterable.iterator()`: every collection decides which `Iterator` to create (GoF cites this case).
- Not to be confused with *static factory methods* such as `List.of(...)`, `Integer.valueOf(...)` or `Calendar.getInstance()`: they are useful, but they are not this GoF pattern (no subclass decides anything).

## Common mistakes

- Annotating a `static` creation method as Factory Method: there is no polymorphism, so it is not the GoF pattern.
- Using `@AbstractFactoryPattern.FactoryMethod` to mark the method: that annotation belongs to Abstract Factory.
- A Creator whose only responsibility is creating objects is probably an Abstract Factory or a simple factory.

## Related patterns

- [Abstract Factory](abstract-factory.md) (`@AbstractFactoryPattern`)
- [Template Method](template-method.md) (`@TemplateMethodPattern`)
- [Prototype](prototype.md) (`@PrototypePattern`)

## See also

- Source code and Javadoc of the annotations: [`FactoryMethodPattern.java`](../../../src/main/java/org/jpatterns/gof/FactoryMethodPattern.java)
- Original JPatterns tests using this pattern: [`FactoryMethodTest.java`](../../../src/test/java/org/jpatterns/gof/FactoryMethodTest.java)
- [Quick reference](../quick-reference.md#factorymethodpattern)

---

← Previous: [Builder](builder.md) · Next: [Prototype](prototype.md) →
