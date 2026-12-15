# Abstract Factory

**English** · [Español](../../es/patrones/abstract-factory.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Creational |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@AbstractFactoryPattern` |
| **Also known as** | Kit |

## Intent

> Provide an interface for creating families of related or dependent objects without specifying their concrete classes.
>
> — GoF, pg 87

## In a nutshell

A factory object creates a whole *family* of related objects (for example, a board and its pieces) so that the client never instantiates concrete classes and cannot mix products of different families by mistake.

## When to use it

- The system must be independent of how its products are created and represented.
- It must be configured with one of several families of products (themes, platforms, providers...).
- Products of the same family are designed to be used together and you want to enforce it.
- You want to expose a library of products revealing only their interfaces.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@AbstractFactoryPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@AbstractFactoryPattern.AbstractFactory` | Interface (or abstract class) that declares one creation method per kind of product. | classes, interfaces and enums | – |
| `@AbstractFactoryPattern.ConcreteFactory` | Implements the creation methods for ONE family of products. | classes, interfaces and enums | – |
| `@AbstractFactoryPattern.AbstractProduct` | Interface of one kind of product (e.g. Board, Piece). | classes, interfaces and enums | – |
| `@AbstractFactoryPattern.ConcreteProduct` | Product created by a concrete factory; belongs to one family. | classes, interfaces and enums | – |
| `@AbstractFactoryPattern.FactoryMethod` | Placed on a METHOD: each creation method of the factories. It is the only role of this pattern that goes on methods. | methods | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@AbstractFactoryPattern` itself

Use `@AbstractFactoryPattern` on a type only when one class plays the whole pattern and the role annotations would not add information; normally prefer the role annotations.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class GameSetFactory {
    <<@AbstractFactory>>
    +createBoard() Board
    +createPiece() Piece
  }
  class ClassicSetFactory { <<@ConcreteFactory>> }
  class TravelSetFactory { <<@ConcreteFactory>> }
  class Board { <<@AbstractProduct>> }
  class Piece { <<@AbstractProduct>> }
  class WoodenBoard { <<@ConcreteProduct>> }
  class WoodenPiece { <<@ConcreteProduct>> }
  class MagneticTravelBoard { <<@ConcreteProduct>> }
  class MagneticPiece { <<@ConcreteProduct>> }
  GameSetFactory <|.. ClassicSetFactory
  GameSetFactory <|.. TravelSetFactory
  Board <|.. WoodenBoard
  Board <|.. MagneticTravelBoard
  Piece <|.. WoodenPiece
  Piece <|.. MagneticPiece
  ClassicSetFactory ..> WoodenBoard : creates
  ClassicSetFactory ..> WoodenPiece : creates
  TravelSetFactory ..> MagneticTravelBoard : creates
  TravelSetFactory ..> MagneticPiece : creates
```

Original structure diagram (GoF notation):

![AbstractFactoryStructure](../../../src/main/java/org/jpatterns/gof/doc-files/AbstractFactoryStructure.gif)

![AbstractFactoryUserViewStructure](../../../src/main/java/org/jpatterns/gof/doc-files/AbstractFactoryUserViewStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`AbstractFactoryExampleTest.java`](../../../src/test/java/org/jpatterns/examples/abstractfactory/AbstractFactoryExampleTest.java).

```java
package org.jpatterns.examples.abstractfactory;

import org.jpatterns.gof.AbstractFactoryPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

@AbstractFactoryPattern.AbstractProduct
interface Board {
  int size();
}

@AbstractFactoryPattern.AbstractProduct
interface Piece {
  String material();
}

@AbstractFactoryPattern.ConcreteProduct
class WoodenBoard implements Board {
  public int size() { return 8; }
}

@AbstractFactoryPattern.ConcreteProduct
class WoodenPiece implements Piece {
  public String material() { return "wood"; }
}

@AbstractFactoryPattern.ConcreteProduct
class MagneticTravelBoard implements Board {
  public int size() { return 6; }
}

@AbstractFactoryPattern.ConcreteProduct
class MagneticPiece implements Piece {
  public String material() { return "magnet"; }
}

@AbstractFactoryPattern.AbstractFactory(
    participants = {Board.class, Piece.class},
    comment = "Every factory creates a consistent family: board + pieces")
interface GameSetFactory {
  @AbstractFactoryPattern.FactoryMethod
  Board createBoard();

  @AbstractFactoryPattern.FactoryMethod
  Piece createPiece();
}

@AbstractFactoryPattern.ConcreteFactory(participants = {WoodenBoard.class, WoodenPiece.class})
class ClassicSetFactory implements GameSetFactory {
  @AbstractFactoryPattern.FactoryMethod
  public Board createBoard() { return new WoodenBoard(); }

  @AbstractFactoryPattern.FactoryMethod
  public Piece createPiece() { return new WoodenPiece(); }
}

@AbstractFactoryPattern.ConcreteFactory(participants = {MagneticTravelBoard.class, MagneticPiece.class})
class TravelSetFactory implements GameSetFactory {
  @AbstractFactoryPattern.FactoryMethod
  public Board createBoard() { return new MagneticTravelBoard(); }

  @AbstractFactoryPattern.FactoryMethod
  public Piece createPiece() { return new MagneticPiece(); }
}

public class AbstractFactoryExampleTest {
  // The client only knows the abstract factory and the abstract products.
  private String describe(GameSetFactory factory) {
    return factory.createBoard().size() + "x" + factory.createPiece().material();
  }

  @Test
  public void eachFactoryCreatesAConsistentFamily() {
    assertEquals("8xwood", describe(new ClassicSetFactory()));
    assertEquals("6xmagnet", describe(new TravelSetFactory()));
  }
}
```

## In Java and Spring

- JDK: `javax.xml.parsers.DocumentBuilderFactory` and `javax.xml.transform.TransformerFactory` return implementations chosen at runtime.
- JDBC: a `java.sql.Connection` creates `Statement`, `PreparedStatement`... objects that all belong to the same driver (family).
- Spring: you rarely write it by hand; injecting a different `@Configuration`/profile that provides a coherent set of beans achieves the same goal.

## Common mistakes

- Confusing it with Factory Method: Abstract Factory is an *object* that creates several related products; Factory Method is *one method* overridden by subclasses.
- Putting `@AbstractFactoryPattern.FactoryMethod` on a class: it only compiles on methods.
- Adding a new kind of product forces you to change the AbstractFactory interface and every ConcreteFactory: say so in `comment` if it is a known trade-off.

## Related patterns

- [Factory Method](factory-method.md) (`@FactoryMethodPattern`)
- [Prototype](prototype.md) (`@PrototypePattern`)
- [Singleton](singleton.md) (`@SingletonPattern`)

## See also

- Source code and Javadoc of the annotations: [`AbstractFactoryPattern.java`](../../../src/main/java/org/jpatterns/gof/AbstractFactoryPattern.java)
- Original JPatterns tests using this pattern: [`AbstractFactoryTest.java`](../../../src/test/java/org/jpatterns/gof/AbstractFactoryTest.java)
- [Quick reference](../quick-reference.md#abstractfactorypattern)

---

Next: [Builder](builder.md) →
