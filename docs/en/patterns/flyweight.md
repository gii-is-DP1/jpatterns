# Flyweight

**English** · [Español](../../es/patrones/flyweight.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Structural |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@FlyweightPattern` |

## Intent

> Use sharing to support large numbers of fine-grained objects efficiently.
>
> — GoF, pg 195

## In a nutshell

When there are huge numbers of similar small objects, share them: keep the *intrinsic* state (identical for many uses) inside a shared immutable object, and pass the *extrinsic* state (position, owner...) as parameters.

## When to use it

- The application uses a large number of objects and storage costs are high.
- Most of the object state can be made extrinsic.
- Object identity does not matter to the application (shared objects will be `==`).

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@FlyweightPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@FlyweightPattern.Flyweight` | Interface through which flyweights receive the extrinsic state. | classes, interfaces and enums | – |
| `@FlyweightPattern.ConcreteFlyweight` | Shared object; stores only intrinsic state and must be immutable. | classes, interfaces and enums | – |
| `@FlyweightPattern.UnsharedConcreteFlyweight` | Implements the Flyweight interface but is not shared (it may hold extrinsic state or contain flyweights). | classes, interfaces and enums | – |
| `@FlyweightPattern.FlyweightFactory` | Creates and manages the pool of flyweights, returning the existing instance when there is one. | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@FlyweightPattern` itself

Use the role annotations; `@FlyweightPattern` can mark the client that computes the extrinsic state.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class SpriteFactory {
    <<@FlyweightFactory>>
    -pool Map
    +get(kind, color) PieceSprite
  }
  class PieceSprite {
    <<@Flyweight>>
    +render(row, column) String
  }
  class SharedPieceSprite {
    <<@ConcreteFlyweight>>
    -kind String
    -color String
  }
  class PlacedPiece { <<@UnsharedConcreteFlyweight>> }
  SpriteFactory o--> "*" PieceSprite : pool
  PieceSprite <|.. SharedPieceSprite
  PieceSprite <|.. PlacedPiece
  PlacedPiece o--> PieceSprite
```

Original structure diagram (GoF notation):

![FlyweightStructure](../../../src/main/java/org/jpatterns/gof/doc-files/FlyweightStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`FlyweightExampleTest.java`](../../../src/test/java/org/jpatterns/examples/flyweight/FlyweightExampleTest.java).

```java
package org.jpatterns.examples.flyweight;

import org.jpatterns.gof.FlyweightPattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

@FlyweightPattern.Flyweight(comment = "Operations receive the extrinsic state as parameters")
interface PieceSprite {
  String render(int row, int column);
}

@FlyweightPattern.ConcreteFlyweight(comment = "Intrinsic (shared, immutable) state: kind and color")
final class SharedPieceSprite implements PieceSprite {
  private final String kind;
  private final String color;

  SharedPieceSprite(String kind, String color) {
    this.kind = kind;
    this.color = color;
  }

  public String render(int row, int column) {
    return color + " " + kind + " at " + row + "," + column;
  }
}

@FlyweightPattern.UnsharedConcreteFlyweight(comment = "Holds extrinsic state and is never shared")
class PlacedPiece implements PieceSprite {
  private final PieceSprite sprite;

  PlacedPiece(PieceSprite sprite) { this.sprite = sprite; }

  public String render(int row, int column) { return "[" + sprite.render(row, column) + "]"; }
}

@FlyweightPattern.FlyweightFactory(participants = SharedPieceSprite.class)
class SpriteFactory {
  private final Map<String, PieceSprite> pool = new HashMap<String, PieceSprite>();

  PieceSprite get(String kind, String color) {
    String key = kind + "/" + color;
    PieceSprite sprite = pool.get(key);
    if (sprite == null) {
      sprite = new SharedPieceSprite(kind, color);
      pool.put(key, sprite);
    }
    return sprite;
  }

  int poolSize() { return pool.size(); }
}

public class FlyweightExampleTest {
  @Test
  public void identicalPiecesShareOneObject() {
    SpriteFactory factory = new SpriteFactory();
    for (int column = 0; column < 8; column++) {
      factory.get("pawn", "white").render(1, column);
      factory.get("pawn", "black").render(6, column);
    }
    assertEquals(2, factory.poolSize()); // 16 pawns, only 2 objects
    assertSame(factory.get("pawn", "white"), factory.get("pawn", "white"));
    assertEquals("[white pawn at 1,3]", new PlacedPiece(factory.get("pawn", "white")).render(1, 3));
  }
}
```

## In Java and Spring

- `Integer.valueOf(int)` returns cached instances for -128..127; `Boolean.valueOf`, `Character.valueOf` too.
- `String.intern()` and the string literal pool.
- In a game: sprites or piece types shared by all the pieces on the board.

## Common mistakes

- Mutable flyweights: changing a shared object changes it for every user.
- Using `==` vs `equals` without understanding sharing (the classic `Integer` 127/128 surprise).
- Applying it without a real memory problem: it adds complexity.

## Related patterns

- [Composite](composite.md) (`@CompositePattern`)
- [State](state.md) (`@StatePattern`)
- [Strategy](strategy.md) (`@StrategyPattern`)

## See also

- Source code and Javadoc of the annotations: [`FlyweightPattern.java`](../../../src/main/java/org/jpatterns/gof/FlyweightPattern.java)
- Original JPatterns tests using this pattern: [`FlyweightTest.java`](../../../src/test/java/org/jpatterns/gof/FlyweightTest.java)
- [Quick reference](../quick-reference.md#flyweightpattern)

---

← Previous: [Facade](facade.md) · Next: [Proxy](proxy.md) →
