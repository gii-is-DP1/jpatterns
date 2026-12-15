# Prototype

**English** · [Español](../../es/patrones/prototype.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Creational |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@PrototypePattern` |

## Intent

> Specify the kinds of objects to create using a prototypical instance, and create new objects by copying this prototype.
>
> — GoF, pg 117

## In a nutshell

New objects are created by *copying* a configured instance (the prototype) instead of calling `new` on a concrete class. A registry of prototypes lets you add new kinds of objects at runtime.

## When to use it

- The classes to instantiate are decided at runtime.
- Creating an object from scratch is expensive or complex, and copying a configured one is easier.
- Instances of a class can have only a few combinations of state: keep one prototype per combination.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@PrototypePattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@PrototypePattern.Prototype` | Declares the operation used to copy itself. | classes, interfaces and enums | – |
| `@PrototypePattern.ConcretePrototype` | Implements the copy (copy constructor, `clone()`, serialization...). | classes, interfaces and enums | – |
| `@PrototypePattern.Operation` | Placed on a METHOD: the copy operation (`copy()`, `clone()`...). | methods | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@PrototypePattern` itself

Use `@PrototypePattern` on the client or prototype registry (prototype manager), which has no role annotation of its own.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class Piece {
    <<@Prototype>>
    +copy()* Piece
  }
  class Pawn {
    <<@ConcretePrototype>>
    +copy() Piece
  }
  class Knight {
    <<@ConcretePrototype>>
    +copy() Piece
  }
  class PieceCatalog {
    -prototypes Map
    +create(key, row, col) Piece
  }
  Piece <|-- Pawn
  Piece <|-- Knight
  PieceCatalog o--> Piece : prototypes
```

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`PrototypeExampleTest.java`](../../../src/test/java/org/jpatterns/examples/prototype/PrototypeExampleTest.java).

```java
package org.jpatterns.examples.prototype;

import org.jpatterns.gof.PrototypePattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;

@PrototypePattern.Prototype(comment = "Pieces are created by copying a configured instance")
abstract class Piece {
  String color;
  int row;
  int column;

  @PrototypePattern.Operation(comment = "The cloning operation")
  abstract Piece copy();

  Piece placedAt(int row, int column) {
    Piece p = copy();
    p.row = row;
    p.column = column;
    return p;
  }
}

@PrototypePattern.ConcretePrototype
class Pawn extends Piece {
  Pawn(String color) { this.color = color; }

  private Pawn(Pawn other) { // copy constructor
    this.color = other.color;
    this.row = other.row;
    this.column = other.column;
  }

  @PrototypePattern.Operation
  Piece copy() { return new Pawn(this); }
}

@PrototypePattern.ConcretePrototype
class Knight extends Piece {
  Knight(String color) { this.color = color; }

  private Knight(Knight other) {
    this.color = other.color;
    this.row = other.row;
    this.column = other.column;
  }

  @PrototypePattern.Operation
  Piece copy() { return new Knight(this); }
}

// Client with a registry of prototypes ("prototype manager").
class PieceCatalog {
  private final Map<String, Piece> prototypes = new HashMap<String, Piece>();

  PieceCatalog() {
    prototypes.put("white-pawn", new Pawn("white"));
    prototypes.put("black-knight", new Knight("black"));
  }

  Piece create(String key, int row, int column) {
    return prototypes.get(key).placedAt(row, column);
  }
}

public class PrototypeExampleTest {
  @Test
  public void newPiecesAreCopiesOfThePrototype() {
    PieceCatalog catalog = new PieceCatalog();
    Piece a = catalog.create("white-pawn", 1, 0);
    Piece b = catalog.create("white-pawn", 1, 1);
    assertNotSame(a, b);
    assertEquals("white", b.color);
    assertEquals(1, b.column);
  }
}
```

## In Java and Spring

- `Object.clone()` + `Cloneable` (with its well-known problems: shallow copies, checked exception).
- Copy constructors and copy factories (`new ArrayList<>(other)`), which are usually preferable to `clone()`.
- Careful: Spring's `@Scope("prototype")` only means *a new bean each time*; it does not copy any instance, so it is not this pattern.

## Common mistakes

- Shallow copies that share mutable fields (lists, arrays) between the prototype and its copies.
- Putting `@PrototypePattern.Operation` on a class: it only compiles on methods.
- Annotating Spring prototype-scoped beans as Prototype pattern.

## Related patterns

- [Abstract Factory](abstract-factory.md) (`@AbstractFactoryPattern`)
- [Composite](composite.md) (`@CompositePattern`)
- [Decorator](decorator.md) (`@DecoratorPattern`)

## See also

- Source code and Javadoc of the annotations: [`PrototypePattern.java`](../../../src/main/java/org/jpatterns/gof/PrototypePattern.java)
- [Quick reference](../quick-reference.md#prototypepattern)

---

← Previous: [Factory Method](factory-method.md) · Next: [Singleton](singleton.md) →
