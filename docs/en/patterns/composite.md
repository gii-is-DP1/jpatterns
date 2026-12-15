# Composite

**English** · [Español](../../es/patrones/composite.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Structural |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@CompositePattern` |

## Intent

> Compose objects into tree structures to represent whole-part hierarchies. Composite lets clients treat individual objects and compositions of objects uniformly.
>
> — GoF, pg 163

## In a nutshell

Objects are organised as a tree in which a group (composite) and a single element (leaf) share the same interface, so clients can treat both in exactly the same way, recursively.

## When to use it

- You want to represent part-whole hierarchies (tournaments made of rounds made of matches, menus, file systems...).
- You want clients to ignore the difference between compositions and individual objects.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@CompositePattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@CompositePattern.Component` | Common interface (or abstract class) for leaves and composites. | classes, interfaces and enums | – |
| `@CompositePattern.Leaf` | Element without children; implements the operations directly. | classes, interfaces and enums | – |
| `@CompositePattern.Composite` | Element with children (other Components); implements the operations by delegating to its children. | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@CompositePattern` itself

Use the three role annotations; `@CompositePattern` can mark the client that builds or traverses the tree.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class Competition {
    <<@Component>>
    +pointsOf(player) int
  }
  class SingleMatch { <<@Leaf>> }
  class Tournament {
    <<@Composite>>
    -children List~Competition~
    +add(c) Tournament
  }
  Competition <|.. SingleMatch
  Competition <|.. Tournament
  Tournament o--> "*" Competition : children
```

Original structure diagram (GoF notation):

![CompositeStructure](../../../src/main/java/org/jpatterns/gof/doc-files/CompositeStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`CompositeExampleTest.java`](../../../src/test/java/org/jpatterns/examples/composite/CompositeExampleTest.java).

```java
package org.jpatterns.examples.composite;

import org.jpatterns.gof.CompositePattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

@CompositePattern.Component(participants = {SingleMatch.class, Tournament.class})
interface Competition {
  int pointsOf(String player);
}

@CompositePattern.Leaf
class SingleMatch implements Competition {
  private final String winner;

  SingleMatch(String winner) { this.winner = winner; }

  public int pointsOf(String player) { return winner.equals(player) ? 3 : 0; }
}

@CompositePattern.Composite(comment = "A tournament (or a round) is made of other competitions")
class Tournament implements Competition {
  private final List<Competition> children = new ArrayList<Competition>();

  Tournament add(Competition c) {
    children.add(c);
    return this;
  }

  public int pointsOf(String player) {
    int total = 0;
    for (Competition c : children) {
      total += c.pointsOf(player); // uniform treatment of leaves and composites
    }
    return total;
  }
}

public class CompositeExampleTest {
  @Test
  public void clientsTreatLeavesAndCompositesUniformly() {
    Competition round1 = new Tournament().add(new SingleMatch("ana")).add(new SingleMatch("luis"));
    Competition round2 = new Tournament().add(new SingleMatch("ana"));
    Competition league = new Tournament().add(round1).add(round2);
    assertEquals(6, league.pointsOf("ana"));
    assertEquals(3, league.pointsOf("luis"));
  }
}
```

## In Java and Spring

- AWT/Swing: `java.awt.Container` is a `Component` that contains other `Component`s.
- The DOM tree of an HTML page, and the tree of React components of the DP1 frontend, follow the same idea.
- JPA: an entity with a `@OneToMany` relationship to its own type (e.g. a category with subcategories).

## Common mistakes

- A class that merely has a list of objects is not a Composite: the container must share the interface of its elements.
- Putting child-management methods (`add`, `remove`) in the Component forces leaves to implement them; GoF discusses this transparency vs. safety trade-off. Explain your choice in `comment`.

## Related patterns

- [Chain of Responsibility](chain-of-responsibility.md) (`@ChainOfResponsibilityPattern`)
- [Decorator](decorator.md) (`@DecoratorPattern`)
- [Flyweight](flyweight.md) (`@FlyweightPattern`)
- [Iterator](iterator.md) (`@IteratorPattern`)
- [Visitor](visitor.md) (`@VisitorPattern`)

## See also

- Source code and Javadoc of the annotations: [`CompositePattern.java`](../../../src/main/java/org/jpatterns/gof/CompositePattern.java)
- Original JPatterns tests using this pattern: [`CompositeTest.java`](../../../src/test/java/org/jpatterns/gof/CompositeTest.java)
- [Quick reference](../quick-reference.md#compositepattern)

---

← Previous: [Bridge](bridge.md) · Next: [Decorator](decorator.md) →
